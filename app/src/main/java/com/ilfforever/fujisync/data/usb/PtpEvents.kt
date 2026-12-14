package com.ilfforever.fujisync.data.usb

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** One PTP event the camera pushed on its interrupt endpoint, such as ObjectAdded. */
data class PtpEvent(val code: Int, val params: List<Int>) {
    val firstParam: Int? get() = params.firstOrNull()
}

object PtpEventCodes {
    const val OBJECT_ADDED = 0x4002
    const val CAPTURE_COMPLETE = 0x400D
    /** Fujifilm's own object added event, listed by libgphoto2. */
    const val FUJI_OBJECT_ADDED = 0xC004

    val OBJECT_ADDED_CODES = setOf(OBJECT_ADDED, FUJI_OBJECT_ADDED)
}

private const val EVENT_CONTAINER_TYPE = 4
private const val EVENT_HEADER_BYTES = 12
private const val EVENT_BUFFER_BYTES = 64

/** Parses an event container (type 4), or returns null for anything else or a cut-off read. */
fun parsePtpEvent(bytes: ByteArray, length: Int = bytes.size): PtpEvent? {
    if (length < EVENT_HEADER_BYTES) return null
    val buffer = ByteBuffer.wrap(bytes, 0, length).order(ByteOrder.LITTLE_ENDIAN)
    val declared = buffer.int
    val type = buffer.short.toInt() and 0xFFFF
    val code = buffer.short.toInt() and 0xFFFF
    buffer.int // transaction ID
    if (type != EVENT_CONTAINER_TYPE || declared < EVENT_HEADER_BYTES) return null
    val paramBytes = minOf(declared, length) - EVENT_HEADER_BYTES
    val params = (0 until paramBytes / Int.SIZE_BYTES).map { buffer.int }
    return PtpEvent(code, params)
}

/**
 * Waits up to [timeoutMs] for one event on the interrupt endpoint. Returns null when the camera
 * sent nothing in that time, or when it has no interrupt endpoint (then it just waits, so the
 * caller's loop keeps the same pace). Read-only, and safe between bulk transactions.
 */
fun OpenPtpConnection.pollEvent(timeoutMs: Int): PtpEvent? {
    val endpoint = interruptIn
    if (endpoint == null) {
        Thread.sleep(timeoutMs.toLong())
        return null
    }
    val buffer = ByteArray(EVENT_BUFFER_BYTES)
    val read = connection.bulkTransfer(endpoint, buffer, buffer.size, timeoutMs)
    if (read <= 0) return null
    return parsePtpEvent(buffer, read)
}
