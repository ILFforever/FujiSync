package com.ilfforever.fujisync.data.tether

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewShotTrackerTest {

    @Test
    fun beforeBaseline_nothingIsNew() {
        val tracker = NewShotTracker()
        assertEquals(emptyList<Int>(), tracker.unseen(listOf(1, 2, 3)))
        assertFalse(tracker.claim(1))
    }

    @Test
    fun filesAlreadyOnTheCamera_areLeftAlone() {
        val tracker = NewShotTracker()
        tracker.setBaseline(listOf(10, 11, 12))
        assertEquals(listOf(13, 14), tracker.unseen(listOf(10, 11, 12, 13, 14)))
    }

    @Test
    fun liveViewFrameObject_isNeverAShot() {
        val tracker = NewShotTracker()
        tracker.setBaseline(emptyList())
        assertEquals(listOf(5), tracker.unseen(listOf(TetherProtocol.LIVE_VIEW_HANDLE, 5)))
        assertFalse(tracker.claim(TetherProtocol.LIVE_VIEW_HANDLE))
    }

    @Test
    fun eventAndPoll_neverPullTheSameShotTwice() {
        val tracker = NewShotTracker()
        tracker.setBaseline(listOf(1))
        assertTrue(tracker.claim(2)) // from the ObjectAdded event
        assertEquals(emptyList<Int>(), tracker.unseen(listOf(1, 2))) // the poll that follows
        assertFalse(tracker.claim(2))
    }

    @Test
    fun busyCamera_isTriedAgainUpToTheLimit() {
        val tracker = NewShotTracker(maxTries = 2)
        tracker.setBaseline(emptyList())
        assertTrue(tracker.claim(7))
        assertTrue(tracker.retryLater(7))
        assertEquals(listOf(7), tracker.unseen(listOf(7)))
        assertTrue(tracker.claim(7))
        assertFalse(tracker.retryLater(7))
        assertEquals(emptyList<Int>(), tracker.unseen(listOf(7)))
    }

    @Test
    fun rawPlusJpeg_bothComeThroughInCameraOrder() {
        val tracker = NewShotTracker()
        tracker.setBaseline(listOf(1))
        assertEquals(listOf(2, 3), tracker.unseen(listOf(1, 2, 3, 3)))
    }

    @Test
    fun releasedHandle_canBeClaimedAgainWhenRecycled() {
        val tracker = NewShotTracker()
        tracker.setBaseline(emptyList())
        assertTrue(tracker.claim(1))
        tracker.release(1)
        assertEquals(listOf(1), tracker.unseen(listOf(1)))
        assertTrue(tracker.claim(1))
    }
}
