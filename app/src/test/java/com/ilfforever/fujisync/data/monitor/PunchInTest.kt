package com.ilfforever.fujisync.data.monitor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PunchInTest {

    @Test
    fun zoomButtonStepsThroughLevelsAndBack() {
        val two = PunchIn().next()
        assertEquals(2f, two.level)
        val four = two.next()
        assertEquals(4f, four.level)
        val off = four.next()
        assertFalse(off.on)
        assertEquals(PunchIn(), off)
    }

    @Test
    fun tapMapsThroughTheZoomToTheFrame() {
        val zoomed = PunchIn(level = 2f, centerX = 0.5f, centerY = 0.5f)
        val (x, y) = zoomed.toFrame(1f, 0f)
        assertEquals(0.75f, x, 0.0001f)
        assertEquals(0.25f, y, 0.0001f)
        assertEquals(0.3f to 0.6f, PunchIn().toFrame(0.3f, 0.6f))
    }

    @Test
    fun panStaysInsideTheFrame() {
        val moved = PunchIn(level = 2f).pan(dx = 5f, dy = -5f)
        assertEquals(0.25f, moved.centerX, 0.0001f)
        assertEquals(0.75f, moved.centerY, 0.0001f)
        assertTrue(moved.on)
    }

    @Test
    fun panDoesNothingAtTheWholeFrame() {
        assertEquals(PunchIn(), PunchIn().pan(0.3f, 0.3f))
    }
}
