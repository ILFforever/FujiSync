package com.ilfforever.fujisync.data.tether

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CameraLookFormatTest {

    @Test
    fun exposureCompShowsStopsWithSign() {
        assertEquals("0", CameraLookFormat.exposureComp(0))
        assertEquals("+0.3", CameraLookFormat.exposureComp(333))
        assertEquals("−0.7", CameraLookFormat.exposureComp(-667))
        assertEquals("+1", CameraLookFormat.exposureComp(1000))
        assertEquals("−3", CameraLookFormat.exposureComp(-3000))
    }

    @Test
    fun rangeBecomesThirds() {
        assertEquals(listOf(-1000, -667, -333, 0, 333, 667, 1000), CameraLookFormat.exposureCompThirds(-1000, 1000))
        assertEquals(emptyList<Int>(), CameraLookFormat.exposureCompThirds(1000, -1000))
    }

    @Test
    fun namesWhiteBalanceAndFilmSimulation() {
        assertEquals("Shade", CameraLookFormat.whiteBalance(0x8006))
        assertEquals("Auto", CameraLookFormat.whiteBalance(0x0002))
        assertNull(CameraLookFormat.whiteBalance(0x1234))
        assertEquals("Cl. Chrome", CameraLookFormat.filmSimulation(11))
        assertEquals("Reala Ace", CameraLookFormat.filmSimulation(20))
        assertNull(CameraLookFormat.filmSimulation(99))
    }
}
