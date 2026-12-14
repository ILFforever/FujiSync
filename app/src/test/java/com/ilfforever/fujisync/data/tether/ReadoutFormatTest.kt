package com.ilfforever.fujisync.data.tether

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadoutFormatTest {

    @Test
    fun shutterShowsFractionsBelowAboutHalfASecond() {
        assertEquals("1/250", ReadoutFormat.shutter(4_000L))
        assertEquals("1/125", ReadoutFormat.shutter(8_000L))
        assertEquals("1/8000", ReadoutFormat.shutter(125L))
        assertEquals("1/2", ReadoutFormat.shutter(500_000L))
    }

    @Test
    fun shutterSnapsLongTimesToTheCamerasStops() {
        assertEquals("1s", ReadoutFormat.shutter(1_000_000L))
        assertEquals("2.5s", ReadoutFormat.shutter(2_519_842L))
        assertEquals("50s", ReadoutFormat.shutter(50_796_833L))
        assertEquals("60s", ReadoutFormat.shutter(64_000_000L))
        assertEquals("4m", ReadoutFormat.shutter(64_000_060L))
        assertEquals("Bulb", ReadoutFormat.shutter(0xFFFFFFFFL))
        assertNull(ReadoutFormat.shutter(0L))
    }

    @Test
    fun apertureDropsTheDecimalOnlyWhenWhole() {
        assertEquals("f/2.8", ReadoutFormat.aperture(280))
        assertEquals("f/4", ReadoutFormat.aperture(400))
        assertEquals("f/11", ReadoutFormat.aperture(1100))
        assertNull(ReadoutFormat.aperture(0))
    }

    @Test
    fun isoReadsTheLowBits() {
        assertEquals("ISO 400", ReadoutFormat.iso(400))
        assertEquals("ISO 3200", ReadoutFormat.iso(3200 or 0x40000000))
        assertEquals("Auto 1", ReadoutFormat.iso(0xFFFFFFFF.toInt()))
        assertEquals("Auto 2", ReadoutFormat.iso(0xFFFFFFFE.toInt()))
        assertEquals("Auto 3", ReadoutFormat.iso(0xFFFFFFFD.toInt()))
        assertEquals("Auto 1", ReadoutFormat.iso(0x80000001.toInt()))
        assertEquals("Auto 2", ReadoutFormat.iso(0x80000002.toInt()))
        assertEquals("Auto 3", ReadoutFormat.iso(0x80000003.toInt()))
        assertEquals("Auto (6400)", ReadoutFormat.iso(0x80000000.toInt() or 6400))
        assertNull(ReadoutFormat.iso(0))
    }

    @Test
    fun batteryScalesThreeStepEnums() {
        // code 0x5001, UINT8, get only, default 3, current 2, enum of 0..3
        val desc = byteArrayOf(0x01, 0x50, 0x02, 0x00, 0x00, 0x03, 0x02, 0x02, 0x04, 0x00, 0, 1, 2, 3)
        assertEquals(66, ReadoutFormat.batteryPercent(desc))
    }

    @Test
    fun batteryPassesPlainPercentagesThrough() {
        val desc = byteArrayOf(0x01, 0x50, 0x02, 0x00, 0x00, 100, 72, 0x00)
        assertEquals(72, ReadoutFormat.batteryPercent(desc))
    }

    @Test
    fun shutterTreatsTheErrorValueAsMissing() {
        assertNull(ReadoutFormat.shutter(0xFFFFL))
    }

    @Test
    fun movieShutterReadsTheCameraString() {
        assertEquals("1/50", ReadoutFormat.movieShutter("1,50.0"))
        assertEquals("1/125", ReadoutFormat.movieShutter("1,125.0"))
        assertEquals("1/24.8", ReadoutFormat.movieShutter("1,24.8"))
        assertNull(ReadoutFormat.movieShutter("0"))
        assertNull(ReadoutFormat.movieShutter("65535,1"))
    }

    @Test
    fun bodyBatteryTakesTheFirstOfThreeSlots() {
        assertEquals(85, ReadoutFormat.bodyBattery("85,0,0"))
        assertEquals(40, ReadoutFormat.bodyBattery("40,100,100"))
        assertNull(ReadoutFormat.bodyBattery(""))
    }
}
