package com.ilfforever.fujisync.data.tether

import android.graphics.Bitmap
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpObjectInfo
import com.ilfforever.fujisync.data.ptp.parsePtpObjectInfo
import com.ilfforever.fujisync.data.ptp.ptpResponseName
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import com.ilfforever.fujisync.data.usb.downloadObject
import com.ilfforever.fujisync.data.uvc.WebcamLog
import kotlinx.coroutines.CancellationException

/** Where [ShotReceiver] reports a shot's progress and pictures. */
internal interface ShotSink {
    fun upsert(shot: IncomingShot)
    fun thumbnail(handle: Int, bitmap: Bitmap)
    fun latest(handle: Int, bitmap: Bitmap)
}

/**
 * Pulls one new shot from the camera onto the phone: reads what it is, shows the camera's
 * thumbnail at once, streams the full file into [TetherShotStore], then shows a screen-sized
 * preview. Every call is a read (GetObjectInfo, GetThumb, GetObject). It never deletes the file
 * from the camera and changes no camera setting.
 *
 * Runs on the session's IO coroutine while it holds the USB lock.
 */
internal class ShotReceiver(
    private val connection: OpenPtpConnection,
    private val store: TetherShotStore,
    private val tracker: NewShotTracker,
    private val sink: ShotSink,
    private val stillRunning: () -> Boolean = { true },
) {
    fun receive(handle: Int) {
        val infoTx = connection.executeCommand(PtpConstants.GET_OBJECT_INFO, listOf(handle))
        if (!infoTx.isOk) {
            val code = infoTx.response.code
            val again = code in TetherProtocol.TRANSIENT_RESPONSES && tracker.retryLater(handle)
            WebcamLog.w("shots: GetObjectInfo(0x%08X) answered %s%s".format(handle, ptpResponseName(code), if (again) ", trying again" else ""))
            return
        }
        val info = infoTx.data?.payload?.let(::parsePtpObjectInfo)
        if (info == null) {
            WebcamLog.w("shots: object 0x%08X had no readable info, skipped".format(handle))
            return
        }
        if (info.isFolder) return

        var shot = IncomingShot(
            handle = handle,
            filename = info.filename.ifBlank { "Shot %08X".format(handle) },
            kind = kindOf(info),
            sizeBytes = info.compressedSize,
        )
        WebcamLog.i("shots: new ${shot.filename} (${shot.kind}, ${info.compressedSize} bytes)")
        if (info.compressedSize == UNKNOWN_SIZE) {
            // PTP sizes stop at 4 GB. Asking for such a file would leave gigabytes unread on the
            // cable and stall live view, so it stays on the card.
            sink.upsert(shot.copy(sizeBytes = 0, status = ShotStatus.Failed, error = "Over 4 GB, so it stays on the card."))
            return
        }
        sink.upsert(shot)
        val hadThumb = showCameraThumbnail(handle, info)

        val pending = runCatching { store.open(info) }.getOrElse {
            sink.upsert(shot.copy(status = ShotStatus.Failed, error = "The phone could not make a file for it."))
            return
        }
        val download = try {
            connection.downloadObject(handle, pending.stream, DOWNLOAD_TIMEOUT_MS) { received, total ->
                if (!stillRunning()) throw CancellationException("Monitor closed during a copy")
                shot = shot.copy(receivedBytes = received, sizeBytes = if (shot.sizeBytes > 0) shot.sizeBytes else total)
                sink.upsert(shot)
            }
        } catch (e: Exception) {
            pending.abort()
            sink.upsert(shot.copy(status = ShotStatus.Failed, error = "The transfer stopped part way."))
            throw e
        }

        if (!download.isOk) {
            pending.abort()
            val code = download.responseCode
            if (code in TetherProtocol.TRANSIENT_RESPONSES && tracker.retryLater(handle)) {
                sink.upsert(shot.copy(receivedBytes = 0))
                return
            }
            sink.upsert(shot.copy(status = ShotStatus.Failed, error = "The camera answered ${ptpResponseName(code)}."))
            return
        }

        pending.commit()
        shot = shot.copy(status = ShotStatus.Saved, receivedBytes = download.bytes, sizeBytes = download.bytes, savedTo = pending.location)
        sink.upsert(shot)
        WebcamLog.i("shots: saved ${shot.filename} to ${pending.location}")

        ShotPreviewDecoder.decodeSaved(info, download.bytes, pending::openSaved)?.let { preview ->
            sink.latest(handle, preview)
            if (!hadThumb) sink.thumbnail(handle, scaledThumb(preview))
        }
    }

    private fun showCameraThumbnail(handle: Int, info: PtpObjectInfo): Boolean {
        if (info.thumbCompressedSize <= 0) return false
        val bytes = runCatching {
            connection.executeCommand(PtpConstants.GET_THUMB, listOf(handle)).takeIf { it.isOk }?.data?.payload
        }.getOrNull() ?: return false
        val bitmap = ShotPreviewDecoder.decodeJpeg(bytes) ?: return false
        sink.thumbnail(handle, bitmap)
        sink.latest(handle, bitmap)
        return true
    }

    private fun scaledThumb(preview: Bitmap): Bitmap {
        val scale = THUMB_EDGE.toFloat() / maxOf(preview.width, preview.height)
        if (scale >= 1f) return preview
        return Bitmap.createScaledBitmap(preview, (preview.width * scale).toInt(), (preview.height * scale).toInt(), true)
    }

    private fun kindOf(info: PtpObjectInfo): String = when {
        info.isJpeg -> "JPEG"
        info.isRaf -> "RAF"
        info.isHeif -> "HEIF"
        else -> info.filename.substringAfterLast('.', "").uppercase().ifBlank { "FILE" }
    }

    private companion object {
        const val DOWNLOAD_TIMEOUT_MS = 15_000
        const val THUMB_EDGE = 320
        /** What PTP reports as the size of a file of 4 GB or more. */
        const val UNKNOWN_SIZE = 0xFFFFFFFFL
    }
}
