package com.ilfforever.fujisync.data.usb

import android.hardware.usb.UsbDevice
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpContainer
import com.ilfforever.fujisync.data.ptp.PtpTransaction
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** The first scan after plugging in, while Android's MTP service still has the camera. */
class PtpSessionConnectTest {
    private val device: UsbDevice = mockk()
    private val factory: UsbPtpConnection = mockk()

    @Test
    fun confusedConnection_isReplacedByAFreshOne() {
        val confused = connection(PARAMETER_NOT_SUPPORTED)
        val fresh = connection(PtpConstants.RESPONSE_OK)
        every { factory.open(device) } returnsMany listOf(confused, fresh)

        val result = factory.openWithSession(device, pauseMs = 0)

        assertSame(fresh, (result as SessionConnectResult.Open).connection)
        verify(exactly = 1) { confused.close() }
        verify(exactly = 0) { fresh.close() }
    }

    @Test
    fun sessionLeftOpenByAndroid_isUsedWithoutAReset() {
        val taken = connection(PtpConstants.RESPONSE_SESSION_ALREADY_OPEN)
        every { taken.ping() } returns true
        every { factory.open(device) } returns taken

        assertSame(taken, (factory.openWithSession(device, pauseMs = 0) as SessionConnectResult.Open).connection)

        verify(exactly = 1) { factory.open(device) }
        verify(exactly = 0) { taken.resetDevice() }
        verify(exactly = 0) { taken.closeSession() }
    }

    @Test
    fun cameraThatOpensAtOnce_isOnlyOpenedOnce() {
        every { factory.open(device) } returns connection(PtpConstants.RESPONSE_OK)
        assertTrue(factory.openWithSession(device, pauseMs = 0) is SessionConnectResult.Open)
        verify(exactly = 1) { factory.open(device) }
    }

    @Test
    fun cameraThatKeepsRefusing_reportsItsAnswer_andLeavesNothingOpen() {
        val refusing = connection(PARAMETER_NOT_SUPPORTED)
        every { factory.open(device) } returns refusing
        val result = factory.openWithSession(device, pauseMs = 0) as SessionConnectResult.Failed
        assertEquals("The camera did not open a PTP session. Last response: ParameterNotSupported.", result.reason)
        verify(exactly = PtpConstants.CONNECT_ATTEMPTS) { refusing.close() }
    }

    private fun connection(answer: Int): OpenPtpConnection = mockk(relaxed = true) {
        every { isUsable } returns true
        every { openSessionResponse(any()) } returns PtpTransaction(null, PtpContainer(12, 3, answer, 1))
    }

    private companion object {
        const val PARAMETER_NOT_SUPPORTED = 0x2006
    }
}
