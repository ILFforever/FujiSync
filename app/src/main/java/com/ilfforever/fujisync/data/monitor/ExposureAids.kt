package com.ilfforever.fujisync.data.monitor

/** Zebra and false color, worked out per pixel from its brightness. Pure, so it is unit tested. */
internal object ExposureAids {

    /** Diagonal stripes 4 px wide over pixels at or above [levelPercent] of full brightness. */
    fun zebra(pixels: IntArray, luma: IntArray, width: Int, levelPercent: Int) {
        val threshold = (levelPercent * 255 + 50) / 100
        for (i in pixels.indices) {
            if (luma[i] < threshold) continue
            val x = i % width
            val y = i / width
            pixels[i] = if (((x + y) / STRIPE) % 2 == 0) STRIPE_DARK else STRIPE_LIGHT
        }
    }

    /**
     * Each pixel as gray, except the bands a camera operator cares about, in the usual
     * monitor colors: crushed blacks purple, near black blue, middle gray green, skin pink,
     * near clipping yellow, clipped red.
     */
    fun falseColor(pixels: IntArray, luma: IntArray) {
        for (i in pixels.indices) pixels[i] = falseColorOf(luma[i])
    }

    fun falseColorOf(level: Int): Int {
        val percent = level * 1000 / 255 // tenths of a percent
        return when {
            percent < 25 -> PURPLE
            percent < 40 -> BLUE
            percent in 380..420 -> GREEN
            percent in 520..560 -> PINK
            percent in 970..989 -> YELLOW
            percent >= 990 -> RED
            else -> gray(level)
        }
    }

    private const val STRIPE = 4
    private val STRIPE_DARK = 0xFF000000.toInt()
    private val STRIPE_LIGHT = 0xFFFFFFFF.toInt()
    private val PURPLE = 0xFF7B3FC4.toInt()
    private val BLUE = 0xFF2F6BFF.toInt()
    private val GREEN = 0xFF34C759.toInt()
    private val PINK = 0xFFFF7AB6.toInt()
    private val YELLOW = 0xFFFFD60A.toInt()
    private val RED = 0xFFFF3B30.toInt()
}
