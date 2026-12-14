package com.ilfforever.fujisync.data.monitor

/**
 * The Monitor page's viewing tools. All of them are drawn on the phone from the picture the
 * camera already sends; none sends anything to the camera.
 */
data class MonitorTools(
    val guide: FrameGuide = FrameGuide.None,
    val thirds: Boolean = false,
    val exposure: ExposureAid = ExposureAid.Off,
    /** Zebra stripes start at this share of full brightness, in percent. */
    val zebraLevel: Int = 95,
    val scope: Scope = Scope.Off,
    val peaking: Boolean = false,
    val peakingColor: PeakingColor = PeakingColor.Gold,
    val peakingLevel: PeakingLevel = PeakingLevel.Medium,
    /** File name of the .cube LUT previewed over the picture, or null for none. */
    val lut: String? = null,
) {
    /** True when a tool needs the picture's pixels, so frames have to be processed. */
    val touchesPixels: Boolean
        get() = exposure != ExposureAid.Off || scope != Scope.Off || peaking || lut != null

    companion object {
        val ZEBRA_LEVELS = listOf(75, 85, 90, 95, 100)
    }
}

/** A crop to frame for, as width over height. Drawn as a mask over the rest of the picture. */
enum class FrameGuide(val label: String, val aspect: Float?) {
    None("Off", null),
    Vertical("9:16", 9f / 16f),
    Portrait("4:5", 4f / 5f),
    Scope("2.39:1", 2.39f),
}

/** Exposure aids. Zebra and false color both recolour the picture, so only one runs at a time. */
enum class ExposureAid(val label: String) { Off("Off"), Zebra("Zebra"), FalseColor("False color") }

enum class Scope(val label: String) { Off("Off"), Histogram("Histogram"), Waveform("Waveform") }

enum class PeakingColor(val label: String, val argb: Int) {
    Gold("Gold", 0xFFC99A4E.toInt()),
    White("White", 0xFFFFFFFF.toInt()),
    Red("Red", 0xFFFF3B30.toInt()),
}

/** How sharp an edge has to be before it is marked. Lower marks more. */
enum class PeakingLevel(val label: String, val threshold: Int) {
    Low("Low", 90),
    Medium("Medium", 60),
    High("High", 36),
}
