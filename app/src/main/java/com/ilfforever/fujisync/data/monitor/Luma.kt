package com.ilfforever.fujisync.data.monitor

/** Rec. 709 brightness of an ARGB pixel, 0 to 255. Integer weights that sum to 256. */
internal fun luma(argb: Int): Int {
    val r = (argb shr 16) and 0xFF
    val g = (argb shr 8) and 0xFF
    val b = argb and 0xFF
    return (54 * r + 183 * g + 19 * b) shr 8
}

internal fun gray(level: Int): Int = (0xFF shl 24) or (level shl 16) or (level shl 8) or level
