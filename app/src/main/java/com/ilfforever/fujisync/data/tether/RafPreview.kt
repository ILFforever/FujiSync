package com.ilfforever.fujisync.data.tether

/**
 * Where the full-size JPEG preview sits inside a Fujifilm RAF file, so a RAW shot can be shown
 * without decoding the raw data. The RAF header starts with "FUJIFILMCCD-RAW " and stores the
 * preview's offset and length as big-endian 32-bit numbers at bytes 84 and 88 (the layout dcraw
 * and LibRaw read).
 */
data class RafPreviewSpan(val offset: Long, val length: Int)

object RafPreview {
    /** How many bytes of the file [locate] needs. */
    const val HEADER_BYTES = 92

    private val MAGIC = "FUJIFILMCCD-RAW ".toByteArray(Charsets.US_ASCII)
    private const val OFFSET_AT = 84
    private const val LENGTH_AT = 88
    private const val MAX_PREVIEW_BYTES = 32 * 1024 * 1024

    fun locate(header: ByteArray, fileSize: Long): RafPreviewSpan? {
        if (header.size < HEADER_BYTES) return null
        if (!MAGIC.indices.all { header[it] == MAGIC[it] }) return null
        val offset = readUInt32Be(header, OFFSET_AT)
        val length = readUInt32Be(header, LENGTH_AT)
        if (offset < HEADER_BYTES || length <= 0 || length > MAX_PREVIEW_BYTES) return null
        if (fileSize > 0 && offset + length > fileSize) return null
        return RafPreviewSpan(offset, length.toInt())
    }

    private fun readUInt32Be(bytes: ByteArray, at: Int): Long =
        ((bytes[at].toLong() and 0xFF) shl 24) or
            ((bytes[at + 1].toLong() and 0xFF) shl 16) or
            ((bytes[at + 2].toLong() and 0xFF) shl 8) or
            (bytes[at + 3].toLong() and 0xFF)
}
