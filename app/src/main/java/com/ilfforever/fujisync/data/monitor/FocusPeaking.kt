package com.ilfforever.fujisync.data.monitor

import kotlin.math.abs

/**
 * Marks sharp edges, as a monitor's focus peaking does. Each pixel's edge strength is the Sobel
 * gradient of brightness over its 3 by 3 neighbourhood, which weighs the middle row and column
 * and so ignores more single-pixel noise than comparing two neighbours. Pure, so it is unit tested.
 */
internal object FocusPeaking {

    fun apply(pixels: IntArray, luma: IntArray, width: Int, height: Int, threshold: Int, color: Int) {
        if (width < 3 || height < 3) return
        for (y in 1 until height - 1) {
            val row = y * width
            for (x in 1 until width - 1) {
                val i = row + x
                if (edgeStrength(luma, i, width) > threshold) pixels[i] = color
            }
        }
    }

    /** Sobel gradient size, |gx| + |gy|, from 0 to 2040 for 8-bit brightness. */
    fun edgeStrength(luma: IntArray, i: Int, width: Int): Int {
        val up = i - width
        val down = i + width
        val gx = (luma[up + 1] + 2 * luma[i + 1] + luma[down + 1]) - (luma[up - 1] + 2 * luma[i - 1] + luma[down - 1])
        val gy = (luma[down - 1] + 2 * luma[down] + luma[down + 1]) - (luma[up - 1] + 2 * luma[up] + luma[up + 1])
        return abs(gx) + abs(gy)
    }

    /** Turns the picture to gray, so coloured peaking marks stand out from a colourful scene. */
    fun monochrome(pixels: IntArray, luma: IntArray) {
        for (i in pixels.indices) pixels[i] = gray(luma[i])
    }
}
