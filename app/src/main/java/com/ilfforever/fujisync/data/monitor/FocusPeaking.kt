package com.ilfforever.fujisync.data.monitor

import kotlin.math.abs

/** Marks sharp edges: where brightness jumps between neighbours by more than a threshold. */
internal object FocusPeaking {

    fun apply(pixels: IntArray, luma: IntArray, width: Int, height: Int, threshold: Int, color: Int) {
        if (width < 3 || height < 3) return
        for (y in 1 until height - 1) {
            val row = y * width
            for (x in 1 until width - 1) {
                val i = row + x
                val dx = abs(luma[i + 1] - luma[i - 1])
                val dy = abs(luma[i + width] - luma[i - width])
                if (dx + dy > threshold) pixels[i] = color
            }
        }
    }
}
