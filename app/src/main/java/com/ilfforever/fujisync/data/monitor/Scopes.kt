package com.ilfforever.fujisync.data.monitor

/** Brightness histogram, waveform and vectorscope from a frame. Pure, so it is unit tested. */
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

    /**
     * A vectorscope as [size] by [size] ARGB pixels: each pixel's colour plotted by its blue and
     * red difference (Rec. 709), so hue is the angle and saturation the distance from the middle.
     * Red sits up and to the left, blue to the right, as on a broadcast scope. Every [step]th
     * pixel is enough for a picture of where the colours are.
     */
    fun vectorscope(pixels: IntArray, size: Int, step: Int = 3): IntArray {
        val counts = IntArray(size * size)
        val half = size / 2f
        val radius = half - 1f
        var plotted = 0
        var i = 0
        while (i < pixels.size) {
            val (x, y) = vectorPoint(pixels[i], half, radius)
            counts[y * size + x]++
            plotted++
            i += step
        }
        // A spot lit by this share of the plotted pixels shows at full strength.
        val full = (plotted / (size * 2f)).coerceAtLeast(1f)
        return IntArray(counts.size) { k ->
            val c = counts[k]
            if (c == 0) 0 else {
                val alpha = (70 + 185 * (c / full).coerceAtMost(1f)).toInt()
                (alpha shl 24) or 0x00FFFFFF
            }
        }
    }

    /** Where one ARGB pixel lands on a vectorscope with its middle at [half] and edge at [radius]. */
    fun vectorPoint(argb: Int, half: Float, radius: Float): Pair<Int, Int> {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        val y = 0.2126f * r + 0.7152f * g + 0.0722f * b
        val cb = (b - y) / 1.8556f
        val cr = (r - y) / 1.5748f
        val max = (2 * half - 1).toInt()
        val x = (half + cb / 127.5f * radius).toInt().coerceIn(0, max)
        val row = (half - cr / 127.5f * radius).toInt().coerceIn(0, max)
        return x to row
    }

    /**
     * An RGB parade as [columns] by [rows] ARGB pixels: the picture's red, green and blue each
     * drawn as their own waveform, side by side in a third of the width and in their own colour.
     * When the three line up on something that should be neutral, the colour is balanced there.
     */
    fun parade(pixels: IntArray, width: Int, height: Int, columns: Int, rows: Int): IntArray {
        val third = columns / 3
        val counts = Array(3) { IntArray(third * rows) }
        val stepY = (height / 120).coerceAtLeast(1)
        var y = 0
        while (y < height) {
            val row = y * width
            for (x in 0 until width) {
                val argb = pixels[row + x]
                val column = x * third / width
                for (ch in 0 until 3) {
                    val value = (argb shr (16 - 8 * ch)) and 0xFF
                    val level = value * (rows - 1) / 255
                    counts[ch][(rows - 1 - level) * third + column]++
                }
            }
            y += stepY
        }
        val full = ((height / stepY) * (width.toFloat() / third) / rows * 6).coerceAtLeast(1f)
        val out = IntArray(columns * rows)
        for (ch in 0 until 3) {
            val tint = PARADE_TINTS[ch]
            for (r in 0 until rows) {
                for (c in 0 until third) {
                    val n = counts[ch][r * third + c]
                    if (n == 0) continue
                    val alpha = (60 + 195 * (n / full).coerceAtMost(1f)).toInt()
                    out[r * columns + ch * third + c] = (alpha shl 24) or tint
                }
            }
        }
        return out
    }

    /** Red, green and blue, lightened a little so they read on a dark panel. */
    private val PARADE_TINTS = intArrayOf(0x00FF5A50, 0x0050E070, 0x005A8CFF)
}
