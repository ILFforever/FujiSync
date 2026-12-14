package com.ilfforever.fujisync.data.monitor

/** Brightness histogram and waveform from a frame's luma. Pure, so it is unit tested. */
internal object Scopes {

    /** Count of pixels at each brightness, 0 to 255. Every [step]th pixel is enough to judge exposure. */
    fun histogram(luma: IntArray, step: Int = 2): IntArray {
        val bins = IntArray(256)
        var i = 0
        while (i < luma.size) {
            bins[luma[i]]++
            i += step
        }
        return bins
    }

    /**
     * A waveform as [columns] by [rows] ARGB pixels: each column of the picture becomes a
     * column of dots at its pixels' brightness, bright at the top. Denser spots glow brighter.
     */
    fun waveform(luma: IntArray, width: Int, height: Int, columns: Int, rows: Int): IntArray {
        val counts = IntArray(columns * rows)
        val stepY = (height / 120).coerceAtLeast(1)
        var y = 0
        while (y < height) {
            val row = y * width
            for (x in 0 until width) {
                val column = x * columns / width
                val level = luma[row + x] * (rows - 1) / 255
                counts[(rows - 1 - level) * columns + column]++
            }
            y += stepY
        }
        val full = ((height / stepY) * (width.toFloat() / columns) / rows * 6).coerceAtLeast(1f)
        return IntArray(counts.size) { i ->
            val c = counts[i]
            if (c == 0) 0 else {
                val alpha = (60 + 195 * (c / full).coerceAtMost(1f)).toInt()
                (alpha shl 24) or 0x00FFFFFF
            }
        }
    }
}
