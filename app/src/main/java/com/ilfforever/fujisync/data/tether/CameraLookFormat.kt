package com.ilfforever.fujisync.data.tether

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Words for exposure compensation, white balance and film simulation as the camera sends them.
 * Pure, so it is unit tested. Short names keep the Monitor readouts on one line.
 */
internal object CameraLookFormat {

    /** Exposure compensation in thousandths of a stop (INT16), such as -667 for minus 2/3. */
    fun exposureComp(thousandths: Int): String {
        if (abs(thousandths) < 50) return "0"
        val stops = thousandths / 1000.0
        val sign = if (stops > 0) "+" else "−"
        val size = abs(stops)
        val text = if (abs(size - size.roundToInt()) < 0.05) size.roundToInt().toString() else String.format(Locale.ROOT, "%.1f", size)
        return sign + text
    }

    /**
     * Steps of a third of a stop from [min] to [max] thousandths, for a body that sends exposure
     * compensation as a range rather than a list. Thirds round as Fujifilm rounds them: 333, 667.
     */
    fun exposureCompThirds(min: Int, max: Int): List<Int> {
        val first = (min * 3.0 / 1000).roundToInt()
        val last = (max * 3.0 / 1000).roundToInt()
        if (last < first) return emptyList()
        return (first..last).map { (it * 1000.0 / 3).roundToInt() }
    }

    /** White balance mode (UINT16), as the camera's own menu names it, shortened. */
    fun whiteBalance(code: Int): String? = WHITE_BALANCE[code]

    /** Film simulation (UINT16), shortened to fit a readout. */
    fun filmSimulation(code: Int): String? = FILM_SIMULATIONS[code]

    private val WHITE_BALANCE = mapOf(
        0x0002 to "Auto",
        0x8020 to "Auto white",
        0x8021 to "Auto ambience",
        0x8008 to "Custom 1",
        0x8009 to "Custom 2",
        0x800A to "Custom 3",
        0x8007 to "Kelvin",
        0x0004 to "Daylight",
        0x8006 to "Shade",
        0x8001 to "Fluor. 1",
        0x8002 to "Fluor. 2",
        0x8003 to "Fluor. 3",
        0x0006 to "Incandescent",
        0x0008 to "Underwater",
    )

    private val FILM_SIMULATIONS = mapOf(
        1 to "Provia",
        2 to "Velvia",
        3 to "Astia",
        4 to "Pro Neg Hi",
        5 to "Pro Neg Std",
        6 to "Mono",
        7 to "Mono Ye",
        8 to "Mono R",
        9 to "Mono G",
        10 to "Sepia",
        11 to "Cl. Chrome",
        12 to "Acros",
        13 to "Acros Ye",
        14 to "Acros R",
        15 to "Acros G",
        16 to "Eterna",
        17 to "Cl. Neg",
        18 to "Bleach Bypass",
        19 to "Nostalgic Neg",
        20 to "Reala Ace",
    )
}
