package com.ilfforever.fujisync.ui.camera

import org.junit.Assert.assertEquals
import org.junit.Test

class PhonePowerTest {
    @Test
    fun computer_isKnownByItsDataLink_evenWhileItCharges() {
        assertEquals(PhonePower.Computer, phonePower(charging = true, dataLink = true, hostMode = false))
        assertEquals(PhonePower.Computer, phonePower(charging = false, dataLink = true, hostMode = false))
    }

    @Test
    fun powerWithoutData_isJustCharging() {
        assertEquals(PhonePower.Charging, phonePower(charging = true, dataLink = false, hostMode = false))
    }

    @Test
    fun phoneAsHost_isNotAComputer() {
        assertEquals(PhonePower.None, phonePower(charging = false, dataLink = true, hostMode = true))
    }

    @Test
    fun nothingPluggedIn() {
        assertEquals(PhonePower.None, phonePower(charging = false, dataLink = false, hostMode = false))
    }
}
