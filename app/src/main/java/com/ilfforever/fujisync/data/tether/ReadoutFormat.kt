package com.ilfforever.fujisync.data.tether

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** Turns the camera's raw readout values into what its own screen shows. Pure, so it is unit tested. */
internal object ReadoutFormat {

    /**
     * Fujifilm sends exposure time in microseconds, with a few codes above 64 s for long
     * exposures. 0xFFFF is the X-H2's error value, not 1/15.
     */
    fun shutter(micros: Long): String? = when {
        micros <= 0L || micros == SHUTTER_ERROR -> null
        micros == 0xFFFFFFFFL -> "Bulb"
        micros == SIXTY_SECONDS -> "60s"
        micros > SIXTY_SECONDS -> LONG_EXPOSURES[micros]
        micros >= 600_000L -> nearestSeconds(micros / 1_000_000.0)
        else -> "1/" + nearestDenominator(1_000_000.0 / micros)
    }

    /**
     * Movie shutter as the X-H2 sends it: "1,<denominator>.<tenths>", such as "1,50.0" or
     * "1,24.8" for synchro scan. "0" and "65535,1" mean it has no value.
     */
    fun movieShutter(text: String): String? {
        val parts = text.trim().split(',')
        if (parts.size != 2 || parts[0] != "1") return null
        val denominator = parts[1].toDoubleOrNull()?.takeIf { it > 0 } ?: return null
        val shown = if (abs(denominator - denominator.roundToInt()) < 0.05) denominator.roundToInt().toString() else String.format(Locale.ROOT, "%.1f", denominator)
        return "1/$shown"
    }

    /** The body's own battery from "<body%>,<grip1%>,<grip2%>". Grip slots read 0 when empty. */
    fun bodyBattery(text: String): Int? =
        text.trim().split(',').firstOrNull()?.trim()?.toIntOrNull()?.takeIf { it in 0..100 }

    /** F-number in hundredths. Zero means the lens does not report one, such as a manual lens. */
    fun aperture(hundredths: Int): String? {
        if (hundredths <= 0) return null
        val f = hundredths / 100.0
        val text = if (f >= 10 || abs(f - f.roundToInt()) < 0.05) f.roundToInt().toString() else String.format(Locale.ROOT, "%.1f", f)
        return "f/$text"
    }

    /**
     * ISO as a signed 32-bit value. High bits carry Auto-ISO / extended-ISO flags:
     * - 0xFFFFFFFF / 0xFFFFFFFE / 0xFFFFFFFD or 0x80000001..0x80000003: Auto 1 / 2 / 3
     * - 0x80000000 | value: Auto ISO (with current or ceiling value)
     * - Low 24 bits: standard or extended ISO number
     */
    fun iso(raw: Int): String? {
        when (raw) {
            ISO_AUTO_1_NEG, ISO_AUTO_1_BIT -> return "Auto 1"
            ISO_AUTO_2_NEG, ISO_AUTO_2_BIT -> return "Auto 2"
            ISO_AUTO_3_NEG, ISO_AUTO_3_BIT -> return "Auto 3"
            ISO_AUTO_BIT -> return "Auto"
        }
        val value = raw and 0x00FFFFFF
        if (value !in 50..1_000_000) return null
        val auto = (raw and ISO_AUTO_BIT) != 0
        return if (auto) "Auto ($value)" else "ISO $value"
    }

    /**
     * Reads a UINT8 DevicePropDesc for battery level and returns a percentage, the way
     * libgphoto2 does: three steps count as thirds, a range is scaled, anything else is
     * already a percentage.
     */
    fun batteryPercent(desc: ByteArray): Int? {
        if (desc.size < 8 || u16(desc, 2) != PTP_UINT8) return null
        val current = desc[6].toInt() and 0xFF
        return when (desc[7].toInt() and 0xFF) {
            FORM_RANGE -> {
                if (desc.size < 10) return null
                val min = desc[8].toInt() and 0xFF
                val max = desc[9].toInt() and 0xFF
                if (max < min) null else ((current - min + 1) * 100 / (max - min + 1)).coerceIn(0, 100)
            }
            FORM_ENUM -> {
                if (desc.size < 10) return null
                val count = u16(desc, 8)
                val highest = (0 until count).mapNotNull { i -> desc.getOrNull(10 + i)?.toInt()?.and(0xFF) }.maxOrNull() ?: 0
                (if (highest == 3) current * 33 else current).coerceIn(0, 100)
            }
            else -> current.coerceIn(0, 100)
        }
    }

    /** The camera rounds long times to its own stops (50.8 s shows as 50s), so snap to them. */
    private fun nearestSeconds(exact: Double): String {
        val stop = SECOND_STOPS.minBy { abs(it - exact) / it }
        return if (stop < 1.0 || stop % 1.0 != 0.0) "${stop}s" else "${stop.roundToInt()}s"
    }

    private fun nearestDenominator(exact: Double): Int =
        STOPS.minBy { abs(it - exact) / it }

    private fun u16(bytes: ByteArray, at: Int): Int =
        (bytes[at].toInt() and 0xFF) or ((bytes[at + 1].toInt() and 0xFF) shl 8)

    private const val PTP_UINT8 = 0x0002
    private const val FORM_RANGE = 1
    private const val FORM_ENUM = 2
    private const val SIXTY_SECONDS = 64_000_000L
    private const val SHUTTER_ERROR = 0xFFFFL
    private const val ISO_AUTO_BIT = 0x80000000.toInt()
    private const val ISO_AUTO_1_BIT = 0x80000001.toInt()
    private const val ISO_AUTO_2_BIT = 0x80000002.toInt()
    private const val ISO_AUTO_3_BIT = 0x80000003.toInt()
    private const val ISO_AUTO_1_NEG = 0xFFFFFFFF.toInt()
    private const val ISO_AUTO_2_NEG = 0xFFFFFFFE.toInt()
    private const val ISO_AUTO_3_NEG = 0xFFFFFFFD.toInt()

    private val LONG_EXPOSURES = mapOf(
        64_000_030L to "2m",
        64_000_060L to "4m",
        64_000_090L to "8m",
        64_000_120L to "15m",
        64_000_150L to "30m",
        64_000_180L to "60m",
    )

    private val SECOND_STOPS = listOf(
        0.6, 0.8, 1.0, 1.3, 1.6, 2.0, 2.5, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0, 13.0, 15.0, 20.0, 25.0,
        30.0, 40.0, 50.0, 60.0,
    )

    private val STOPS = listOf(
        2, 3, 4, 5, 6, 8, 10, 13, 15, 20, 25, 30, 40, 50, 60, 80, 100, 125, 160, 180, 200, 250,
        320, 400, 500, 640, 800, 1000, 1250, 1600, 2000, 2500, 3200, 4000, 5000, 6400, 8000,
        10000, 12800, 16000, 20000, 25000, 32000,
    )
}
