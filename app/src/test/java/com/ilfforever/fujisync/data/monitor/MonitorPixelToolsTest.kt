package com.ilfforever.fujisync.data.monitor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class MonitorPixelToolsTest {

    @Test
    fun lumaUsesRec709Weights() {
        assertEquals(255, luma(0xFFFFFFFF.toInt()))
        assertEquals(0, luma(0xFF000000.toInt()))
        assertEquals(182, luma(0xFF00FF00.toInt()))
    }

    @Test
    fun zebraOnlyStripesPixelsAboveTheLevel() {
        val pixels = intArrayOf(1, 2, 3, 4)
        val levels = intArrayOf(10, 241, 243, 255)
        ExposureAids.zebra(pixels, levels, width = 4, levelPercent = 95) // 95% is 242
        assertEquals(1, pixels[0])
        assertEquals(2, pixels[1])
        assertNotEquals(3, pixels[2])
        assertNotEquals(4, pixels[3])
    }

    @Test
    fun falseColorMarksTheEnds() {
        assertEquals(0xFFFF3B30.toInt(), ExposureAids.falseColorOf(255))
        assertEquals(0xFF7B3FC4.toInt(), ExposureAids.falseColorOf(2))
        assertEquals(0xFF34C759.toInt(), ExposureAids.falseColorOf(102)) // 40%
        assertEquals(gray(170), ExposureAids.falseColorOf(170))
    }

    @Test
    fun peakingMarksAHardEdgeButNotFlatAreas() {
        val w = 5
        val h = 3
        val luma = IntArray(w * h) { i -> if (i % w >= 3) 255 else 0 }
        val pixels = IntArray(w * h)
        FocusPeaking.apply(pixels, luma, w, h, threshold = 60, color = 7)
        assertEquals(0, pixels[1 * w + 1])
        assertEquals(7, pixels[1 * w + 2])
        assertEquals(7, pixels[1 * w + 3])
    }

    @Test
    fun peakingIgnoresASingleNoisyPixelAtMediumSensitivity() {
        val w = 5
        val h = 5
        val luma = IntArray(w * h) { 100 }
        luma[2 * w + 2] = 140 // one pixel 40 levels brighter, like sensor noise
        val pixels = IntArray(w * h)
        FocusPeaking.apply(pixels, luma, w, h, threshold = PeakingLevel.Medium.threshold, color = 7)
        assertEquals(0, pixels.count { it == 7 })
    }

    @Test
    fun peakingMonochromeTurnsThePictureGray() {
        val pixels = intArrayOf(0xFFFF0000.toInt())
        FocusPeaking.monochrome(pixels, intArrayOf(54))
        assertEquals(gray(54), pixels[0])
    }

    @Test
    fun histogramCountsEverySecondPixel() {
        val bins = Scopes.histogram(intArrayOf(0, 0, 255, 255))
        assertEquals(1, bins[0])
        assertEquals(1, bins[255])
    }

    @Test
    fun waveformPutsBrightPixelsAtTheTop() {
        val luma = IntArray(4) { 255 }
        val dots = Scopes.waveform(luma, width = 2, height = 2, columns = 2, rows = 4)
        assertNotEquals(0, dots[0])
        assertEquals(0, dots[3 * 2])
    }

    @Test
    fun guideKeepsFullHeightForNarrowCrops() {
        val r = guideRect(300f, 200f, 9f / 16f)
        assertEquals(200f, r.height, 0.01f)
        assertEquals(112.5f, r.width, 0.01f)
        assertEquals(93.75f, r.left, 0.01f)
    }

    @Test
    fun guideKeepsFullWidthForWideCrops() {
        val r = guideRect(300f, 200f, 2.39f)
        assertEquals(300f, r.width, 0.01f)
        assertEquals(125.52f, r.height, 0.01f)
    }

    @Test
    fun vectorscopePutsGreyInTheMiddleAndRedUpLeft() {
        val half = 64f
        val radius = 63f
        assertEquals(64 to 64, Scopes.vectorPoint(0xFF808080.toInt(), half, radius))
        val (rx, ry) = Scopes.vectorPoint(0xFFFF0000.toInt(), half, radius)
        assert(rx < 64 && ry < 64) { "red at $rx,$ry" }
        val (bx, _) = Scopes.vectorPoint(0xFF0000FF.toInt(), half, radius)
        assert(bx > 64) { "blue at $bx" }
    }
}
