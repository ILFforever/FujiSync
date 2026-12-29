package com.ilfforever.fujisync.data.monitor

import kotlin.math.ln
import kotlin.math.pow

/**
 * Fujifilm's log curves, from Fujifilm's F-Log and F-Log2 data sheets. A code value (0 to 1 of
 * full range) maps back to scene light, where 0.18 is middle gray.
 */
enum class LogCurve(
    val label: String,
    private val a: Double,
    private val b: Double,
    private val c: Double,
    private val d: Double,
    private val e: Double,
    private val f: Double,
    private val cut2: Double,
    /**
     * Roughly where the sensor runs out, in stops over middle gray. F-Log's curve tops out first
     * (about 5.3 stops). F-Log2's curve reaches past what the sensor holds, so it is capped at
     * about 6.5 stops, near 86 percent. An estimate, to be checked against a real clip.
     */
    private val sensorStops: Double,
) {
    FLog("F-Log", 0.555556, 0.009468, 0.344676, 0.790453, 8.735631, 0.092864, 0.100537775223865, 5.3),
    FLog2("F-Log2", 5.555556, 0.064829, 0.245281, 0.384316, 8.799461, 0.092864, 0.100686685370811, 6.5),
    ;

    /** Stops over middle gray where clipping starts: the curve's top or the sensor's, whichever comes first. */
    val clipStops: Double get() = minOf(stopsFromGray(1.0), sensorStops)

    /** Scene light for a code value. */
    fun toLinear(code: Double): Double =
        if (code >= cut2) (10.0.pow((code - d) / c) - b) / a else (code - f) / e

    /** Stops above (positive) or below middle gray for a code value. Very dark codes come out far below. */
    fun stopsFromGray(code: Double): Double {
        val linear = toLinear(code).coerceAtLeast(1e-6)
        return ln(linear / MIDDLE_GRAY) / ln(2.0)
    }

    private companion object {
        const val MIDDLE_GRAY = 0.18
    }
}

/**
 * False color by stops for log footage, as Accsoon and Atomos offer it. Plain false color reads
 * brightness as it lands on screen, which says little about a flat log picture; this reads each
 * level back through the log curve and colours it by how many stops it sits from middle gray.
 * Pure, so it is unit tested.
 */
internal object LogFalseColor {

    /** One colour per brightness level, 0 to 255: a band colour where one applies, gray elsewhere. */
    fun table(curve: LogCurve): IntArray {
        val top = curve.clipStops
        return IntArray(256) { level -> colorAt(curve.stopsFromGray(level / 255.0), top, level) }
    }

    fun apply(pixels: IntArray, luma: IntArray, table: IntArray) {
        for (i in pixels.indices) pixels[i] = table[luma[i]]
    }

    /**
     * The bands, in stops from middle gray: more than 5 under purple, 3.5 to 5 under blue, within a
     * third of a stop of gray green, two thirds to one and a third over pink (where most skin sits),
     * from a stop below clipping yellow, and the last third of a stop red.
     */
    fun colorAt(stops: Double, top: Double, level: Int): Int = when {
        stops >= top - 0.33 -> RED
        stops >= top - 1.0 -> YELLOW
        stops < -5.0 -> PURPLE
        stops < -3.5 -> BLUE
        stops in -0.33..0.33 -> GREEN
        stops in 0.67..1.33 -> PINK
        else -> gray(level)
    }

    private val PURPLE = 0xFF7B3FC4.toInt()
    private val BLUE = 0xFF2F6BFF.toInt()
    private val GREEN = 0xFF34C759.toInt()
    private val PINK = 0xFFFF7AB6.toInt()
    private val YELLOW = 0xFFFFD60A.toInt()
    private val RED = 0xFFFF3B30.toInt()
}
