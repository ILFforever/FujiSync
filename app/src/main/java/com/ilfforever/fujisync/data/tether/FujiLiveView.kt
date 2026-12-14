package com.ilfforever.fujisync.data.tether

import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.ptp.ptpResponseName
import com.ilfforever.fujisync.data.usb.OpenPtpConnection

/** How asking the camera for live view went. */
sealed interface LiveViewStart {
    data object Started : LiveViewStart

    /** The body offers no live view over this connection, so it is not in tether mode. */
    data object NotTetherMode : LiveViewStart

    data class Refused(val responseCode: Int) : LiveViewStart {
        val responseName: String get() = ptpResponseName(responseCode)
        /** Busy or access denied: the camera was mid-task, or an earlier live view was never closed. */
        val wasBusy: Boolean get() = responseCode in TetherProtocol.TRANSIENT_RESPONSES
    }
}

/**
 * Live view over an open PTP session. Not thread safe: one caller drives [start], then
 * [nextFrame] in a loop, then [stop], all while holding the USB lock.
 *
 * It changes no camera setting. Open capture, the frame object and its delete only touch the
 * camera's working memory (X-H2 firmware 5.33 analysis), and the firmware does not check who
 * holds control before it starts live view, so FujiSync never takes it.
 */
class FujiLiveView(
    private val connection: OpenPtpConnection,
    private val info: PtpDeviceInfo,
) {
    private var openCaptureTransaction: Int? = null

    fun start(): LiveViewStart {
        if (!info.supportsOperation(TetherProtocol.INITIATE_OPEN_CAPTURE)) return LiveViewStart.NotTetherMode
        val code = openCapture()
        return if (code == PtpConstants.RESPONSE_OK) LiveViewStart.Started else LiveViewStart.Refused(code)
    }

    /**
     * Reads one frame. Returns the JPEG bytes, or null when the camera had no frame ready in
     * time (not an error: the caller just asks again). Throws when the USB link fails.
     */
    fun nextFrame(): ByteArray? {
        if (!waitForFrameObject()) return null

        var jpeg: ByteArray? = null
        for (attempt in 0 until GET_TRIES) {
            val transaction = connection.executeCommand(
                code = PtpConstants.GET_OBJECT,
                params = listOf(TetherProtocol.LIVE_VIEW_HANDLE),
            )
            if (transaction.isOk) {
                jpeg = transaction.data?.payload
                break
            }
            if (transaction.response.code !in TetherProtocol.TRANSIENT_RESPONSES) break
            Thread.sleep(BUSY_WAIT_MS)
        }
        // The camera holds the next frame until this one is deleted, so always delete it.
        connection.executeCommand(TetherProtocol.DELETE_OBJECT, listOf(TetherProtocol.LIVE_VIEW_HANDLE, 0))
        return jpeg?.takeIf { it.isJpeg() }
    }

    /** Releases any stale frame object so the camera encodes the next one. Never throws. */
    fun nudgeBuffer() {
        runCatching {
            connection.executeCommand(TetherProtocol.DELETE_OBJECT, listOf(TetherProtocol.LIVE_VIEW_HANDLE, 0))
        }
    }

    /**
     * Ends live view. Never throws. Skipping this leaves the camera answering busy to the next
     * open capture until the cable is unplugged, so every exit path calls it.
     */
    fun stop() {
        openCaptureTransaction?.let { transactionId ->
            runCatching { connection.executeCommand(TetherProtocol.TERMINATE_OPEN_CAPTURE, listOf(transactionId)) }
        }
        openCaptureTransaction = null
    }

    /**
     * The camera answers busy or access denied while it is mid-task (changing mode, saving,
     * in a menu). Those pass, so wait them out with growing pauses, a bit over 3 s in all.
     */
    private fun openCapture(): Int {
        var last = PtpConstants.RESPONSE_OK
        var pause = OPEN_FIRST_PAUSE_MS
        for (attempt in 0 until OPEN_TRIES) {
            val transaction = connection.executeCommand(TetherProtocol.INITIATE_OPEN_CAPTURE, listOf(0, 0))
            if (transaction.isOk) {
                openCaptureTransaction = transaction.response.transactionId
                return PtpConstants.RESPONSE_OK
            }
            last = transaction.response.code
            if (last !in TetherProtocol.TRANSIENT_RESPONSES || attempt == OPEN_TRIES - 1) return last
            Thread.sleep(pause)
            pause = (pause * 2).coerceAtMost(OPEN_MAX_PAUSE_MS)
        }
        return last
    }

    /** The frame object appears once the camera has encoded the next frame. */
    private fun waitForFrameObject(): Boolean {
        for (attempt in 0 until INFO_TRIES) {
            val transaction = connection.executeCommand(
                code = PtpConstants.GET_OBJECT_INFO,
                params = listOf(TetherProtocol.LIVE_VIEW_HANDLE),
            )
            if (transaction.isOk) return true
            if (transaction.response.code != TetherProtocol.RESPONSE_INVALID_OBJECT_HANDLE) return false
            Thread.sleep(INFO_WAIT_MS)
        }
        return false
    }

    private fun ByteArray.isJpeg(): Boolean =
        size > 4 && this[0] == 0xFF.toByte() && this[1] == 0xD8.toByte()

    private companion object {
        const val OPEN_TRIES = 8
        const val OPEN_FIRST_PAUSE_MS = 50L
        const val OPEN_MAX_PAUSE_MS = 800L
        const val INFO_TRIES = 20
        const val INFO_WAIT_MS = 5L
        const val GET_TRIES = 5
        const val BUSY_WAIT_MS = 2L
    }
}
