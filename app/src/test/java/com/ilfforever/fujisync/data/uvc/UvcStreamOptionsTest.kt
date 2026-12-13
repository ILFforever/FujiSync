package com.ilfforever.fujisync.data.uvc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UvcStreamOptionsTest {

    private fun mjpeg(w: Int, h: Int, fps: Int) = UvcStreamOption(UvcFrameFormat.Mjpeg, w, h, fps)
    private fun yuyv(w: Int, h: Int, fps: Int) = UvcStreamOption(UvcFrameFormat.Yuyv, w, h, fps)

    // What macOS listed for the X-H2 (fw 5.33): 1080p and 4K, each at six rates.
    // The library reports 59.94 as 59, 29.97 as 29 and 23.976 as 23.
    private val xh2 = listOf(59, 50, 29, 25, 24, 23).flatMap { listOf(mjpeg(1920, 1080, it), mjpeg(3840, 2160, it)) }

    @Test
    fun `X-H2 list defaults to 1080p near 30 fps`() {
        assertEquals(mjpeg(1920, 1080, 29), UvcStreamOptions.pickDefault(xh2))
    }

    @Test
    fun `exact 30 fps wins over 29`() {
        assertEquals(mjpeg(1920, 1080, 30), UvcStreamOptions.pickDefault(listOf(mjpeg(1920, 1080, 29), mjpeg(1920, 1080, 30))))
    }

    @Test
    fun `MJPEG is preferred over YUYV at the same size`() {
        val picked = UvcStreamOptions.pickDefault(listOf(yuyv(1920, 1080, 30), mjpeg(1920, 1080, 30)))
        assertEquals(UvcFrameFormat.Mjpeg, picked?.format)
    }

    @Test
    fun `without 1080p the largest size up to 1080 lines is used`() {
        val picked = UvcStreamOptions.pickDefault(listOf(mjpeg(3840, 2160, 30), mjpeg(1280, 720, 30), mjpeg(640, 480, 30)))
        assertEquals(mjpeg(1280, 720, 30), picked)
    }

    @Test
    fun `only 4K offered falls back to 4K`() {
        assertEquals(mjpeg(3840, 2160, 25), UvcStreamOptions.pickDefault(listOf(mjpeg(3840, 2160, 25))))
    }

    @Test
    fun `tie on distance to 30 takes the lower rate`() {
        assertEquals(mjpeg(1920, 1080, 25), UvcStreamOptions.pickDefault(listOf(mjpeg(1920, 1080, 35), mjpeg(1920, 1080, 25))))
    }

    @Test
    fun `empty list has no default`() {
        assertNull(UvcStreamOptions.pickDefault(emptyList()))
    }

    @Test
    fun `sorted puts MJPEG first then larger sizes then higher rates`() {
        val sorted = UvcStreamOptions.sorted(listOf(yuyv(640, 480, 30), mjpeg(1920, 1080, 29), mjpeg(3840, 2160, 29), mjpeg(1920, 1080, 59)))
        assertEquals(
            listOf(mjpeg(3840, 2160, 29), mjpeg(1920, 1080, 59), mjpeg(1920, 1080, 29), yuyv(640, 480, 30)),
            sorted,
        )
    }
}
