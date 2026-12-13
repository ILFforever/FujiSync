package com.ilfforever.fujisync.data.uvc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UvcDescriptorParserTest {

    private fun bytes(vararg values: Int) = values.map { it.toByte() }

    /** Standard interface descriptor (9 bytes). */
    private fun iface(number: Int, cls: Int, subclass: Int) = bytes(9, 0x04, number, 0, 0, cls, subclass, 0, 0)

    private fun le16(v: Int) = bytes(v and 0xFF, (v shr 8) and 0xFF)

    private fun mjpegFormat() = bytes(11, 0x24, 0x06, 1, 2, 0, 1, 0, 0, 0, 0)

    private fun guidFormat(subtype: Int, fourCc: String): List<Byte> {
        val guid = fourCc.map { it.code.toByte() } + List(12) { 0.toByte() }
        return bytes(27, 0x24, subtype, 1, 1) + guid + bytes(16, 1, 0, 0, 0, 0)
    }

    private fun frame(subtype: Int, w: Int, h: Int): List<Byte> =
        bytes(30, 0x24, subtype, 1, 0) + le16(w) + le16(h) + List(30 - 9) { 0.toByte() }

    @Test
    fun `reads MJPEG sizes from the video streaming interface`() {
        val raw = (iface(1, 0x0E, 0x02) + mjpegFormat() + frame(0x07, 1920, 1080) + frame(0x07, 3840, 2160)).toByteArray()
        val formats = UvcDescriptorParser.parse(raw)
        assertEquals(1, formats.size)
        assertEquals(UvcWireFormat.Mjpeg, formats[0].format)
        assertEquals(listOf(1920 to 1080, 3840 to 2160), formats[0].sizes)
    }

    @Test
    fun `names H264 frame based streams by their four letter code`() {
        val raw = (iface(1, 0x0E, 0x02) + guidFormat(0x10, "H264") + frame(0x11, 3840, 2160)).toByteArray()
        val f = UvcDescriptorParser.parse(raw).single()
        assertEquals(UvcWireFormat.FrameBased, f.format)
        assertEquals("H264", f.fourCc)
        assertEquals("Frame based (H264)", f.label)
        assertEquals(listOf(3840 to 2160), f.sizes)
    }

    @Test
    fun `ignores class specific descriptors outside video streaming`() {
        // Video control interface (subclass 1) and audio (class 1) carry 0x24 descriptors too.
        val raw = (iface(0, 0x0E, 0x01) + mjpegFormat() + iface(2, 0x01, 0x02) + mjpegFormat()).toByteArray()
        assertTrue(UvcDescriptorParser.parse(raw).isEmpty())
    }

    @Test
    fun `stops cleanly on a truncated descriptor`() {
        val raw = (iface(1, 0x0E, 0x02) + mjpegFormat() + bytes(30, 0x24, 0x07)).toByteArray()
        assertEquals(1, UvcDescriptorParser.parse(raw).size)
    }

    @Test
    fun `lists several formats in order`() {
        val raw = (
            iface(1, 0x0E, 0x02) + guidFormat(0x04, "YUY2") + frame(0x05, 640, 480) +
                mjpegFormat() + frame(0x07, 1920, 1080)
            ).toByteArray()
        val formats = UvcDescriptorParser.parse(raw)
        assertEquals(listOf("Uncompressed (YUY2)", "MJPEG"), formats.map { it.label })
        assertEquals(listOf(640 to 480), formats[0].sizes)
    }
}
