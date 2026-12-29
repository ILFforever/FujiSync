package com.ilfforever.fujisync.data.tether

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BracketPlanTest {
    private val thirds = CameraLookFormat.exposureCompThirds(-3000, 3000)

    @Test
    fun threeFramesOneStopApartAroundZero() {
        assertEquals(listOf(0, -1000, 1000), BracketPlan.targets(thirds, current = 0, frames = 3, stepThirds = 3))
    }

    @Test
    fun fiveFramesAThirdApartAroundTheCurrentValue() {
        assertEquals(
            listOf(667, 333, 1000, 0, 1333),
            BracketPlan.targets(thirds, current = 667, frames = 5, stepThirds = 1),
        )
    }

    @Test
    fun refusesABracketPastTheRange() {
        assertNull(BracketPlan.targets(thirds, current = 2667, frames = 3, stepThirds = 3))
    }
}
