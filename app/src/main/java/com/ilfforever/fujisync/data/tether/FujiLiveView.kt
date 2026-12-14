package com.ilfforever.fujisync.data.tether

import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.ptp.ptpResponseName
import com.ilfforever.fujisync.data.ptp.uint16Le
import com.ilfforever.fujisync.data.usb.OpenPtpConnection

/** How asking the camera for live view went. */
sealed interface LiveViewStart {
    /** Frames can be read. [tookControl] says whether FujiSync had to take USB control first. */
    data class Started(val tookControl: Boolean) : LiveViewStart

    /** The body offers no live view over this connection, so it is not in tether mode. */
    data object NotTetherMode : LiveViewStart

    data class Refused(val responseCode: Int) : LiveViewStart {
        val responseName: String get() = ptpResponseName(responseCode)
    }
}

/**
 * Live view over an open PTP session. Not thread safe: one caller drives [start], then
 * [nextFrame] in a loop, then [stop], all while holding the USB lock.
 *
 * The only camera setting it can change is [TetherProtocol.PRIORITY_MODE], and only when the
 * camera refuses live view without it. [stop] puts it back.
 */
class FujiLiveView(
    private val connection: OpenPtpConnection,
    private val info: PtpDeviceInfo,
) {
    private var openCaptureTransaction: Int? = null
    private var tookControl = false

    fun start(): LiveViewStart {
        if (!info.supportsOperation(TetherProtocol.INITIATE_OPEN_CAPTURE)) return LiveViewStart.NotTetherMode

        var code = openCapture()
        if (code != PtpConstants.RESPONSE_OK && TetherProtocol.PRIORITY_MODE in info.supportedDeviceProperties) {
            // Some firmware wants USB control before it starts live view. One write, undone in stop().
            if (setPriority(TetherProtocol.PRIORITY_USB)) {
                tookControl = true
                code = openCapture()
            }
        }
        if (code == PtpConstants.RESPONSE_OK) return LiveViewStart.Started(tookControl)

        handBackControl()
        return LiveViewStart.Refused(code)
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
            val code = transaction.response.code
            if (transaction.isOk) {
                jpeg = transaction.data?.payload
                break
            }
            if (code != TetherProtocol.RESPONSE_DEVICE_BUSY && code != TetherProtocol.RESPONSE_ACCESS_DENIED) break
            Thread.sleep(BUSY_WAIT_MS)
        }
        // Deleting the object is what tells the camera to make the next frame.
        connection.executeCommand(TetherProtocol.DELETE_OBJECT, listOf(TetherProtocol.LIVE_VIEW_HANDLE, 0))
        return jpeg?.takeIf { it.isJpeg() }
    }

    /** Ends live view and hands control back if FujiSync took it. Never throws. */
    fun stop() {
        openCaptureTransaction?.let { transactionId ->
            runCatching { connection.executeCommand(TetherProtocol.TERMINATE_OPEN_CAPTURE, listOf(transactionId)) }
        }
        openCaptureTransaction = null
        handBackControl()
    }

    private fun openCapture(): Int {
        var last = PtpConstants.RESPONSE_OK
        for (attempt in 0 until OPEN_TRIES) {
            val transaction = connection.executeCommand(TetherProtocol.INITIATE_OPEN_CAPTURE, listOf(0, 0))
            if (transaction.isOk) {
                openCaptureTransaction = transaction.response.transactionId
                return PtpConstants.RESPONSE_OK
            }
            last = transaction.response.code
            Thread.sleep(OPEN_RETRY_MS)
        }
        return last
    }

    /** The frame object appears a few milliseconds after the last one was deleted. */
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

    private fun handBackControl() {
        if (!tookControl) return
        runCatching { setPriority(TetherProtocol.PRIORITY_CAMERA) }
        tookControl = false
    }

    private fun setPriority(value: Int): Boolean =
        connection.executeCommandWithData(
            code = PtpConstants.SET_DEVICE_PROP_VALUE,
            params = listOf(TetherProtocol.PRIORITY_MODE),
            payload = uint16Le(value),
        ).isOk

    private fun ByteArray.isJpeg(): Boolean =
        size > 4 && this[0] == 0xFF.toByte() && this[1] == 0xD8.toByte()

    private companion object {
        const val OPEN_TRIES = 5
        const val OPEN_RETRY_MS = 50L
        const val INFO_TRIES = 20
        const val INFO_WAIT_MS = 5L
        const val GET_TRIES = 5
        const val BUSY_WAIT_MS = 2L
    }
}
