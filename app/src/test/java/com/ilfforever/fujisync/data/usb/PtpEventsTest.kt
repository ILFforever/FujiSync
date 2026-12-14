package com.ilfforever.fujisync.data.usb

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class PtpEventsTest {

    private fun container(type: Int, code: Int, vararg params: Int): ByteArray {
        val length = 12 + params.size * 4
        val buffer = ByteBuffer.allocate(length).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(length)
        buffer.putShort(type.toShort())
        buffer.putShort(code.toShort())
        buffer.putInt(0)
        params.forEach { buffer.putInt(it) }
        return buffer.array()
    }

    @Test
    fun parsesObjectAdded() {
        val event = parsePtpEvent(container(4, PtpEventCodes.OBJECT_ADDED, 0x00000042))
        assertEquals(PtpEventCodes.OBJECT_ADDED, event!!.code)
        assertEquals(0x42, event.firstParam)
    }

    @Test
    fun parsesFujiObjectAdded() {
        val event = parsePtpEvent(container(4, PtpEventCodes.FUJI_OBJECT_ADDED, 7))
        assertEquals(true, event!!.code in PtpEventCodes.OBJECT_ADDED_CODES)
    }

    @Test
    fun ignoresAResponseContainer() {
        assertNull(parsePtpEvent(container(3, 0x2001)))
    }

    @Test
    fun readShorterThanDeclared_keepsWholeParamsOnly() {
        val bytes = container(4, PtpEventCodes.OBJECT_ADDED, 1, 2, 3)
        assertEquals(listOf(1, 2), parsePtpEvent(bytes, length = 12 + 8 + 2)!!.params)
    }

    @Test
    fun tooShort_givesNothing() {
        assertNull(parsePtpEvent(ByteArray(8)))
    }
}
