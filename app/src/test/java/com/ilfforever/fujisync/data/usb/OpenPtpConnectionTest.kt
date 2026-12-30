package com.ilfforever.fujisync.data.usb

import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpTransportException
import com.ilfforever.fujisync.data.uvc.WebcamLog
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** What one missed reply does to the connection: fatal for recipe work, survivable for live view. */
class OpenPtpConnectionTest {
    private val usb: UsbDeviceConnection = mockk(relaxed = true)
    private val bulkOut: UsbEndpoint = mockk()
    private val bulkIn: UsbEndpoint = mockk()

    @Before fun setUp() {
        mockkObject(WebcamLog)
        justRun { WebcamLog.w(any()) }
        every { usb.bulkTransfer(bulkOut, any(), any(), any(), any()) } answers { arg(3) }
    }

    @After fun tearDown() = unmockkObject(WebcamLog)

    @Test
    fun timeout_poisonsNormalConnection() {
        val connection = connection(tolerant = false)
        cameraIsSilent()
        assertThrows(PtpTransportException::class.java) { connection.executeCommand(GET_INFO) }
        assertFalse(connection.isUsable)
    }

    @Test
    fun timeout_leavesTolerantConnectionWorking_evenWhenReplyIsLate() {
        val connection = connection(tolerant = true)
        cameraIsSilent()
        assertThrows(PtpTransportException::class.java) { connection.executeCommand(GET_INFO) }
        assertTrue(connection.isUsable)

        // The reply to transaction 1 turns up while transaction 2 is being read.
        cameraAnswersOk(transactionId = 1)
        assertTrue(connection.executeCommand(GET_INFO).isOk)
    }

    @Test
    fun everyOpenSession_isNumberedOne() {
        // An X-H2 refuses an OpenSession numbered above 1, which is what a counted retry sends.
        val sent = mutableListOf<Int>()
        every { usb.bulkTransfer(bulkOut, any(), any(), any(), any()) } answers {
            sent += secondArg<ByteArray>()[8].toInt()
            arg(3)
        }
        val connection = connection(tolerant = false)
        cameraAnswersOk(transactionId = 1)
        connection.openSessionResponse()
        connection.openSessionResponse()
        assertEquals(listOf(1, 1), sent)
    }

    private fun connection(tolerant: Boolean) =
        OpenPtpConnection(usb, mockk(relaxed = true), bulkOut, bulkIn, null, tolerant)

    private fun cameraIsSilent() {
        every { usb.bulkTransfer(bulkIn, any(), any(), any()) } returns -1
    }

    private fun cameraAnswersOk(transactionId: Int) {
        val reply = byteArrayOf(12, 0, 0, 0, 3, 0, 0x01, 0x20, transactionId.toByte(), 0, 0, 0)
        every { usb.bulkTransfer(bulkIn, any(), any(), any()) } answers {
            reply.copyInto(secondArg<ByteArray>())
            reply.size
        }
    }

    private companion object {
        const val GET_INFO = PtpConstants.GET_DEVICE_INFO
    }
}
