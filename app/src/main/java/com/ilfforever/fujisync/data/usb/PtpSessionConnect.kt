package com.ilfforever.fujisync.data.usb

import android.hardware.usb.UsbDevice
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.ptpResponseName

/** A connection with a session open on it, or why there is none. */
sealed interface SessionConnectResult {
    data class Open(val connection: OpenPtpConnection) : SessionConnectResult
    data class Failed(val reason: String) : SessionConnectResult
}

/**
 * Opens the camera and a PTP session, starting over on a fresh connection when the camera refuses.
 *
 * Android's own MTP service opens every camera the moment it is plugged in, and claiming the
 * interface takes it away from that service, often with its session still open. That session is
 * used as it is, as long as the camera answers on it. The close and reset in
 * [openSessionWhenReady], meant for bodies that need more help, is kept for the last connection,
 * when nothing gentler has worked.
 *
 * Blocks, like everything in PtpSessionStartup; call it on `Dispatchers.IO`.
 */
fun UsbPtpConnection.openWithSession(
    device: UsbDevice,
    pauseMs: Long = PtpConstants.RECONNECT_PAUSE_MS,
): SessionConnectResult {
    var reason = "Unable to open the camera's PTP USB interface."
    repeat(PtpConstants.CONNECT_ATTEMPTS) { attempt ->
        if (attempt > 0) Thread.sleep(pauseMs)
        val connection = open(device) ?: return@repeat
        val last = attempt == PtpConstants.CONNECT_ATTEMPTS - 1
        when (val start = if (last) connection.openSessionWhenReady() else connection.openOrJoinSession()) {
            is SessionStartResult.Failed -> {
                reason = start.reason
                connection.close()
            }

            else -> return SessionConnectResult.Open(connection)
        }
    }
    return SessionConnectResult.Failed(reason)
}

/** One OpenSession, no resets. An already open session is joined if the camera answers on it. */
private fun OpenPtpConnection.openOrJoinSession(): SessionStartResult {
    val code = runCatching { openSessionResponse().response.code }.getOrNull()
        ?: return SessionStartResult.Failed("The camera did not answer over USB.")
    if (code == PtpConstants.RESPONSE_OK) return SessionStartResult.Opened
    if (code == PtpConstants.RESPONSE_SESSION_ALREADY_OPEN) {
        joinOpenSession()
        if (ping()) return SessionStartResult.Recovered
    }
    return SessionStartResult.Failed("The camera did not open a PTP session. Last response: ${ptpResponseName(code)}.")
}
