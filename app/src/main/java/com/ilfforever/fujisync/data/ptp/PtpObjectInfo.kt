package com.ilfforever.fujisync.data.ptp

import java.nio.BufferUnderflowException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The parts of a standard PTP ObjectInfo dataset (ISO 15740, answer to GetObjectInfo) that
 * tether shooting needs: what the object is, how big it is and what it is called.
 */
data class PtpObjectInfo(
    val storageId: Int,
    val objectFormat: Int,
    val compressedSize: Long,
    val thumbFormat: Int,
    val thumbCompressedSize: Long,
    val imageWidth: Int,
    val imageHeight: Int,
    val parentObject: Int,
    val filename: String,
    val captureDate: String,
) {
    /** A folder (association), such as a new DCIM/100_FUJI. Never a shot. */
    val isFolder: Boolean get() = objectFormat == PtpObjectFormats.ASSOCIATION

    val isJpeg: Boolean get() = objectFormat == PtpObjectFormats.EXIF_JPEG ||
        filename.endsWith(".JPG", ignoreCase = true) || filename.endsWith(".JPEG", ignoreCase = true)

    val isRaf: Boolean get() = objectFormat == PtpObjectFormats.FUJI_RAF ||
        filename.endsWith(".RAF", ignoreCase = true)

    val isHeif: Boolean get() = filename.endsWith(".HIF", ignoreCase = true) ||
        filename.endsWith(".HEIF", ignoreCase = true) || filename.endsWith(".HEIC", ignoreCase = true)
}

object PtpObjectFormats {
    const val ASSOCIATION = 0x3001
    const val EXIF_JPEG = 0x3801
    /** Fujifilm RAF, the code libgphoto2 lists for Fuji raw files. */
    const val FUJI_RAF = 0xB103
}

private const val OBJECT_INFO_FIXED_BYTES = 52

/** Parses a GetObjectInfo payload, or returns null when it is too short or cut off mid-field. */
fun parsePtpObjectInfo(payload: ByteArray): PtpObjectInfo? {
    if (payload.size < OBJECT_INFO_FIXED_BYTES) return null
    return try {
        val buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
        val storageId = buffer.int
        val objectFormat = buffer.short.toInt() and 0xFFFF
        buffer.short // protection status
        val compressedSize = buffer.int.toLong() and 0xFFFFFFFFL
        val thumbFormat = buffer.short.toInt() and 0xFFFF
        val thumbCompressedSize = buffer.int.toLong() and 0xFFFFFFFFL
        buffer.int // thumb width
        buffer.int // thumb height
        val imageWidth = buffer.int
        val imageHeight = buffer.int
        buffer.int // image bit depth
        val parentObject = buffer.int
        buffer.short // association type
        buffer.int // association description
        buffer.int // sequence number
        val filename = readInlinePtpString(buffer)
        val captureDate = readInlinePtpString(buffer)
        PtpObjectInfo(
            storageId = storageId,
            objectFormat = objectFormat,
            compressedSize = compressedSize,
            thumbFormat = thumbFormat,
            thumbCompressedSize = thumbCompressedSize,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            parentObject = parentObject,
            filename = filename,
            captureDate = captureDate,
        )
    } catch (_: BufferUnderflowException) {
        null
    }
}

/** A PTP string read from a shared cursor: a count byte, then UTF-16LE units with a trailing null. */
private fun readInlinePtpString(buffer: ByteBuffer): String {
    if (!buffer.hasRemaining()) return ""
    val count = buffer.get().toInt() and 0xFF
    if (count == 0) return ""
    val builder = StringBuilder(count)
    repeat(count) { index ->
        val unit = buffer.short.toInt() and 0xFFFF
        if (index < count - 1 && unit != 0) builder.append(unit.toChar())
    }
    return builder.toString()
}
