package com.ilfforever.fujisync.data.uvc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FrameStallTrackerTest {

    private fun tracker() = FrameStallTracker(stallAfterMs = 1_500, lostAfterMs = 8_000, noFirstFrameAfterMs = 10_000)

    @Test
    fun `starting until the first frame`() {
        val t = tracker()
        t.begin(0)
        assertEquals(FeedHealth.Starting, t.snapshot(2_000).health)
        assertNull(t.snapshot(2_000).firstFrameMs)
    }

    @Test
    fun `slow first frame like the X-H2 is still starting, not an error`() {
        val t = tracker()
        t.begin(0)
        assertEquals(FeedHealth.Starting, t.snapshot(2_270).health)
        t.onFrame(2_270)
        val s = t.snapshot(2_280)
        assertEquals(FeedHealth.Live, s.health)
        assertEquals(2_270L, s.firstFrameMs)
    }

    @Test
    fun `no first frame after ten seconds`() {
        val t = tracker()
        t.begin(0)
        assertEquals(FeedHealth.NoFirstFrame, t.snapshot(10_000).health)
    }

    @Test
    fun `one 871 ms gap does not count as a stall`() {
        val t = tracker()
        t.begin(0)
        var now = 2_000L
        repeat(30) { t.onFrame(now); now += 33 }
        now += 871
        assertEquals(FeedHealth.Live, t.snapshot(now).health)
        t.onFrame(now)
        assertEquals(FeedHealth.Live, t.snapshot(now + 10).health)
        assertEquals(871L + 33L, t.snapshot(now + 10).longestGapMs)
    }

    @Test
    fun `late frame is stalled, then lost, then live again`() {
        val t = tracker()
        t.begin(0)
        t.onFrame(2_000)
        assertEquals(FeedHealth.Stalled, t.snapshot(3_600).health)
        assertEquals(FeedHealth.Lost, t.snapshot(10_000).health)
        t.onFrame(10_100)
        assertEquals(FeedHealth.Live, t.snapshot(10_150).health)
    }

    @Test
    fun `bursts are counted like any frame`() {
        val t = tracker()
        t.begin(0)
        // 60 frames over 2 s, arriving in bursts of three 1 ms apart every 100 ms.
        var now = 1_000L
        repeat(20) {
            t.onFrame(now); t.onFrame(now + 1); t.onFrame(now + 2)
            now += 100
        }
        val s = t.snapshot(now)
        assertEquals(FeedHealth.Live, s.health)
        assertEquals(30f, s.fps, 1.5f)
    }

    @Test
    fun `steady 30 fps reads about 30`() {
        val t = tracker()
        t.begin(0)
        var now = 2_000L
        repeat(150) { t.onFrame(now); now += 33 }
        assertEquals(30f, t.snapshot(now).fps, 1f)
    }

    @Test
    fun `begin resets the stats`() {
        val t = tracker()
        t.begin(0)
        t.onFrame(100)
        t.onFrame(900)
        t.begin(1_000)
        val s = t.snapshot(1_100)
        assertEquals(0L, s.frames)
        assertEquals(0L, s.longestGapMs)
        assertEquals(FeedHealth.Starting, s.health)
    }
}
