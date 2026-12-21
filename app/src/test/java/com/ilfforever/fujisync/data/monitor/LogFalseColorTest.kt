package com.ilfforever.fujisync.data.monitor

import org.junit.Assert.assertEquals
import org.junit.Test

class LogFalseColorTest {

    @Test
    fun middleGrayLandsWhereFujifilmPutsIt() {
        // F-Log puts 18% gray near 46% and F-Log2 near 39%, per Fujifilm's data sheets.
        assertEquals(0.0, LogCurve.FLog.stopsFromGray(0.459), 0.05)
        assertEquals(0.0, LogCurve.FLog2.stopsFromGray(0.391), 0.05)
    }

    @Test
    fun clippingStartsWhereTheCurveOrSensorRunsOut() {
        assertEquals(5.3, LogCurve.FLog.clipStops, 0.05)
        assertEquals(6.5, LogCurve.FLog2.clipStops, 0.001)
    }

    @Test
    fun bandsFollowStopsFromGray() {
        val top = 6.5
        assertEquals(0xFF34C759.toInt(), LogFalseColor.colorAt(0.1, top, 100))
        assertEquals(0xFFFF7AB6.toInt(), LogFalseColor.colorAt(1.0, top, 120))
        assertEquals(0xFFFFD60A.toInt(), LogFalseColor.colorAt(5.8, top, 200))
        assertEquals(0xFFFF3B30.toInt(), LogFalseColor.colorAt(6.4, top, 220))
        assertEquals(0xFF7B3FC4.toInt(), LogFalseColor.colorAt(-6.0, top, 20))
        assertEquals(gray(150), LogFalseColor.colorAt(2.5, top, 150))
    }

    @Test
    fun paradeSplitsTheChannelsIntoThirds() {
        val red = 0xFFFF0000.toInt()
        val dots = Scopes.parade(intArrayOf(red, red), width = 2, height = 1, columns = 6, rows = 4)
        // Red at full sits on the top row of the first third; green and blue at zero on the bottom rows of theirs.
        assert(dots[0] != 0) { "red trace missing" }
        assert(dots[3 * 6 + 2] != 0) { "green trace missing" }
        assert(dots[3 * 6 + 4] != 0) { "blue trace missing" }
        assertEquals(0, dots[0 * 6 + 2])
    }
}
