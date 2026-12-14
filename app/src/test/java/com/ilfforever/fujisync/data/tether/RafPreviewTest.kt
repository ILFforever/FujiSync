package com.ilfforever.fujisync.data.tether

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RafPreviewTest {

    private fun header(offset: Long, length: Long, magic: String = "FUJIFILMCCD-RAW "): ByteArray {
        val bytes = ByteArray(RafPreview.HEADER_BYTES)
        magic.toByteArray(Charsets.US_ASCII).copyInto(bytes)
        fun putBe(at: Int, value: Long) {
            bytes[at] = (value shr 24).toByte()
            bytes[at + 1] = (value shr 16).toByte()
            bytes[at + 2] = (value shr 8).toByte()
            bytes[at + 3] = value.toByte()
        }
        putBe(84, offset)
        putBe(88, length)
        return bytes
    }

    @Test
    fun readsTheEmbeddedJpegSpan() {
        val span = RafPreview.locate(header(offset = 0x94, length = 2_500_000), fileSize = 30_000_000)
        assertEquals(RafPreviewSpan(0x94, 2_500_000), span)
    }

    @Test
    fun notARaf_givesNothing() {
        assertNull(RafPreview.locate(header(0x94, 1000, magic = "NOTAFUJIRAWFILE!"), fileSize = 10_000))
    }

    @Test
    fun spanPastTheEndOfTheFile_givesNothing() {
        assertNull(RafPreview.locate(header(offset = 9_000, length = 2_000), fileSize = 10_000))
    }

    @Test
    fun shortHeader_givesNothing() {
        assertNull(RafPreview.locate(ByteArray(40), fileSize = 10_000))
    }
}
