package com.ilfforever.fujisync.data.ptp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class PtpObjectInfoTest {

    private fun objectInfo(format: Int, size: Long, filename: String, date: String = "20261214T200102"): ByteArray {
        val name = encodePtpString(filename)
        val captured = encodePtpString(date)
        val modified = encodePtpString("")
        val keywords = encodePtpString("")
        val buffer = ByteBuffer.allocate(52 + name.size + captured.size + modified.size + keywords.size)
            .order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(0x00010001) // storage
        buffer.putShort(format.toShort())
        buffer.putShort(0) // protection
        buffer.putInt(size.toInt())
        buffer.putShort(0x3801.toShort()) // thumb format
        buffer.putInt(9_000) // thumb size
        buffer.putInt(160); buffer.putInt(120) // thumb w/h
        buffer.putInt(7728); buffer.putInt(5152) // image w/h
        buffer.putInt(24) // bit depth
        buffer.putInt(0) // parent
        buffer.putShort(0) // association type
        buffer.putInt(0) // association desc
        buffer.putInt(0) // sequence
        buffer.put(name); buffer.put(captured); buffer.put(modified); buffer.put(keywords)
        return buffer.array()
    }

    @Test
    fun parsesAJpegShot() {
        val info = parsePtpObjectInfo(objectInfo(PtpObjectFormats.EXIF_JPEG, 18_400_000, "DSCF0042.JPG"))
        assertNotNull(info)
        info!!
        assertEquals("DSCF0042.JPG", info.filename)
        assertEquals("20261214T200102", info.captureDate)
        assertEquals(18_400_000L, info.compressedSize)
        assertEquals(9_000L, info.thumbCompressedSize)
        assertEquals(7728, info.imageWidth)
        assertTrue(info.isJpeg)
        assertFalse(info.isRaf)
        assertFalse(info.isFolder)
    }

    @Test
    fun recognisesRafByCodeOrName() {
        assertTrue(parsePtpObjectInfo(objectInfo(PtpObjectFormats.FUJI_RAF, 50_000_000, "DSCF0043.RAF"))!!.isRaf)
        assertTrue(parsePtpObjectInfo(objectInfo(0x3000, 50_000_000, "DSCF0044.RAF"))!!.isRaf)
    }

    @Test
    fun folderIsNotAShot() {
        assertTrue(parsePtpObjectInfo(objectInfo(PtpObjectFormats.ASSOCIATION, 0, "100_FUJI"))!!.isFolder)
    }

    @Test
    fun sizeAbove2GbStaysPositive() {
        val info = parsePtpObjectInfo(objectInfo(PtpObjectFormats.FUJI_RAF, 0xF0000000L, "BIG.RAF"))
        assertEquals(0xF0000000L, info!!.compressedSize)
    }

    @Test
    fun cutOffPayload_givesNothing() {
        val full = objectInfo(PtpObjectFormats.EXIF_JPEG, 1, "DSCF0042.JPG")
        assertNull(parsePtpObjectInfo(full.copyOf(30)))
        assertNull(parsePtpObjectInfo(full.copyOf(60)))
    }
}
