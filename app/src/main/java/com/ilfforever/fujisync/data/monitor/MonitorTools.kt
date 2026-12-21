package com.ilfforever.fujisync.data.monitor

/**
 * The Monitor page's viewing tools. All of them are drawn on the phone from the picture the
 * camera already sends; none sends anything to the camera.
 */
data class MonitorTools(
    val guide: FrameGuide = FrameGuide.None,
    val thirds: Boolean = false,
    /** Action and title safe areas, at 90 and 80 percent of the guide or the whole picture. */
    val safeArea: Boolean = false,
    /** Stretches the picture sideways for footage shot through an anamorphic lens. */
    val desqueeze: Desqueeze = Desqueeze.Off,
    val exposure: ExposureAid = ExposureAid.Off,
    /** The log curve the camera records in, for false color by stops. */
    val logCurve: LogCurve = LogCurve.FLog2,
    /** Zebra stripes start at this share of full brightness, in percent. */
    val zebraLevel: Int = 95,
    val scope: Scope = Scope.Off,
    val peaking: Boolean = false,
    val peakingColor: PeakingColor = PeakingColor.Gold,
    val peakingLevel: PeakingLevel = PeakingLevel.Medium,
    /** Shows the picture in black and white while peaking is on, so the marks stand out. */
    val peakingMono: Boolean = false,
    /** File name of the .cube LUT previewed over the picture, or null for none. */
    val lut: String? = null,
    /** With a LUT on, the scopes measure the camera's own picture from before it, not the LUT's. */
    val scopesBeforeLut: Boolean = false,
    /** How strongly the saved reference frame shows over the picture, in percent; 0 hides it. */
    val referenceOpacity: Int = 0,
    /** Draws a red border round the picture while the camera records video. */
    val recordBorder: Boolean = true,
) {
    /** True when a tool needs the picture's pixels, so frames have to be processed. */
    val touchesPixels: Boolean
        get() = exposure != ExposureAid.Off || scope != Scope.Off || peaking || lut != null

    /** True when something is drawn over the picture's framing: a guide, the grid or safe areas. */
    val framesPicture: Boolean
        get() = guide.aspect != null || thirds || safeArea

    companion object {
        val ZEBRA_LEVELS = listOf(75, 85, 90, 95, 100)
        val REFERENCE_OPACITIES = listOf(0, 25, 50, 75)
    }
}

/** A crop to frame for, as width over height. Drawn as a mask over the rest of the picture. */
enum class FrameGuide(val label: String, val aspect: Float?) {
    None("Off", null),
    Vertical("9:16", 9f / 16f),
    Portrait("4:5", 4f / 5f),
    Square("1:1", 1f),
    Classic("4:3", 4f / 3f),
    Flat("1.85:1", 1.85f),
    Scope("2.39:1", 2.39f),
    /** The Hasselblad XPan's panorama, 65 by 24 mm. */
    XPan("XPan 65:24", 65f / 24f),
}

/**
 * How much to stretch the picture sideways. An anamorphic lens squeezes the scene into the
 * frame; the monitor stretches it back so people look right while framing.
 */
enum class Desqueeze(val label: String, val factor: Float) {
    Off("Off", 1f),
    X133("1.33×", 1.33f),
    X15("1.5×", 1.5f),
    X18("1.8×", 1.8f),
    X2("2×", 2f),
}

/** Exposure aids. Each recolours the picture, so only one runs at a time. */
enum class ExposureAid(val label: String) {
    Off("Off"),
    Zebra("Zebra"),
    FalseColor("False color"),
    /** False color by stops from middle gray, read back through the F-Log or F-Log2 curve. */
    LogStops("Log stops"),
}

enum class Scope(val label: String) {
    Off("Off"),
    Histogram("Histogram"),
    Waveform("Waveform"),
    /** Where the picture's colours sit by hue and strength, with the skin tone line. */
    Vectorscope("Vectorscope"),
    /** Red, green and blue waveforms side by side, for balancing colour across the frame. */
    Parade("RGB parade"),
}

/** Peaking colours, as monitors offer them: pick the one that differs most from the scene. */
enum class PeakingColor(val label: String, val argb: Int) {
    Gold("Gold", 0xFFC99A4E.toInt()),
    White("White", 0xFFFFFFFF.toInt()),
    Red("Red", 0xFFFF3B30.toInt()),
    Yellow("Yellow", 0xFFFFD60A.toInt()),
    Green("Green", 0xFF34C759.toInt()),
    Blue("Blue", 0xFF2F6BFF.toInt()),
}

/** How strong an edge has to be before it is marked, on the Sobel scale of 0 to 2040. Higher sensitivity marks more. */
enum class PeakingLevel(val label: String, val threshold: Int) {
    Low("Low", 420),
    Medium("Medium", 280),
    High("High", 170),
}
