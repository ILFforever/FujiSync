package com.ilfforever.fujisync.data.usb

import android.os.Build
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpContainer
import com.ilfforever.fujisync.data.ptp.PtpProtocolException
import java.io.OutputStream

/** How one GetObject went: the camera's answer and how many file bytes were written out. */
data class ObjectDownload(val responseCode: Int, val bytes: Long) {
    val isOk: Boolean get() = responseCode == PtpConstants.RESPONSE_OK
}

/**
 * Streams one object (a full JPEG or RAF) from the camera into [out] with GetObject.
 *
 * [OpenPtpConnection.executeCommand] holds a whole container in memory and refuses anything over
 * [PtpConstants.MAX_SMALL_CONTAINER_BYTES] (4 MiB), which a 40 MP JPEG or any RAF passes easily.
 * This reads the data phase chunk by chunk and writes it straight to [out], so a file of any
 * size costs one chunk of memory. Read-only: it asks for a file and changes nothing on the camera.
 *
 * Must run while holding the app's USB lock, like every other PTP call.
 */
fun OpenPtpConnection.downloadObject(
    handle: Int,
    out: OutputStream,
    timeoutMs: Int = PtpConstants.STANDARD_TIMEOUT_MS,
    onProgress: (received: Long, total: Long) -> Unit = { _, _ -> },
): ObjectDownload {
    sendCommandOnly(PtpConstants.GET_OBJECT, listOf(handle), timeoutMs)

    val chunk = ByteArray(downloadChunkBytes())
    val firstRead = connection.bulkTransfer(bulkIn, chunk, chunk.size, timeoutMs)
    if (firstRead < PtpContainer.HEADER_BYTES) {
        throw PtpProtocolException("GetObject: no PTP header came back.")
    }
    val header = readHeader(chunk)
    if (header.type == PtpConstants.CONTAINER_RESPONSE) {
        // Refused before any data, such as an object that is gone or a camera that is busy.
        return ObjectDownload(responseCode = header.code, bytes = 0)
    }
    if (header.type != PtpConstants.CONTAINER_DATA) {
        throw PtpProtocolException("GetObject: unexpected container type ${header.type}.")
    }
    if (header.length == UNKNOWN_LENGTH) {
        throw PtpProtocolException("GetObject: files over 4 GB are not supported.")
    }

    val total = header.length - PtpContainer.HEADER_BYTES
    var received = 0L
    val firstPayload = (minOf(firstRead.toLong(), header.length) - PtpContainer.HEADER_BYTES).toInt()
    if (firstPayload > 0) {
        out.write(chunk, PtpContainer.HEADER_BYTES, firstPayload)
        received += firstPayload
    }
    onProgress(received, total)

    var lastReported = received
    while (received < total) {
        val want = minOf(chunk.size.toLong(), total - received).toInt()
        val read = connection.bulkTransfer(bulkIn, chunk, want, timeoutMs)
        if (read <= 0) {
            throw PtpProtocolException("GetObject: the camera stopped sending at $received of $total bytes.")
        }
        out.write(chunk, 0, read)
        received += read
        if (received - lastReported >= PROGRESS_STEP_BYTES || received == total) {
            lastReported = received
            onProgress(received, total)
        }
    }

    return ObjectDownload(responseCode = readResponseCode(timeoutMs), bytes = received)
}

private data class ContainerHeader(val length: Long, val type: Int, val code: Int)

private fun readHeader(bytes: ByteArray): ContainerHeader {
    val length = (bytes[0].toLong() and 0xFF) or
        ((bytes[1].toLong() and 0xFF) shl 8) or
        ((bytes[2].toLong() and 0xFF) shl 16) or
        ((bytes[3].toLong() and 0xFF) shl 24)
    val type = (bytes[4].toInt() and 0xFF) or ((bytes[5].toInt() and 0xFF) shl 8)
    val code = (bytes[6].toInt() and 0xFF) or ((bytes[7].toInt() and 0xFF) shl 8)
    return ContainerHeader(length, type, code)
}

/**
 * Reads the response container that closes the transaction. A data phase that ends exactly on a
 * USB packet boundary is followed by a zero-length packet, which arrives here as an empty read,
 * so one empty read is skipped before giving up.
 */
private fun OpenPtpConnection.readResponseCode(timeoutMs: Int): Int {
    val buffer = ByteArray(RESPONSE_BUFFER_BYTES)
    repeat(RESPONSE_READ_TRIES) {
        val read = connection.bulkTransfer(bulkIn, buffer, buffer.size, timeoutMs)
        if (read >= PtpContainer.HEADER_BYTES) {
            val header = readHeader(buffer)
            if (header.type == PtpConstants.CONTAINER_RESPONSE) return header.code
            throw PtpProtocolException("GetObject: expected the response, got container type ${header.type}.")
        }
        if (read < 0) throw PtpProtocolException("GetObject: no response after the file.")
    }
    throw PtpProtocolException("GetObject: no response after the file.")
}

/** Android 9 and later take large bulk reads in one call; older versions cap a call at 16 KB. */
private fun downloadChunkBytes(): Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) LARGE_CHUNK_BYTES else PtpConstants.BULK_CHUNK_SIZE

private const val UNKNOWN_LENGTH = 0xFFFFFFFFL
private const val LARGE_CHUNK_BYTES = 256 * 1024
private const val PROGRESS_STEP_BYTES = 512 * 1024L
private const val RESPONSE_BUFFER_BYTES = 512
private const val RESPONSE_READ_TRIES = 2
