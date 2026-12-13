package com.ilfforever.fujisync.data.uvc

import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbManager
import android.os.SystemClock

/**
 * A bench that reads a webcam-mode body's video stream with no video library in the way, and
 * logs what actually arrives. It does the standard UVC stream setup (probe, commit) for the
 * 1080p MJPEG mode, then reads the stream endpoint for a few seconds and counts bytes and frames.
 * Video only: no PTP and no camera setting is touched. Everything goes to [WebcamLog].
 */
class UvcRawBench(private val usbManager: UsbManager) {

    private class Mode(val formatIndex: Int, val frameIndex: Int, val width: Int, val height: Int, val intervals: List<Int>, val defaultInterval: Int)

    fun run(device: UsbDevice) {
        WebcamLog.i("rawbench: start on ${device.deviceName}")
        val connection = usbManager.openDevice(device)
        if (connection == null) {
            WebcamLog.e("rawbench: openDevice returned null (usb permission held: ${usbManager.hasPermission(device)})")
            return
        }
        try {
            runOn(device, connection)
        } catch (t: Throwable) {
            WebcamLog.e("rawbench: failed", t)
        } finally {
            connection.close()
            WebcamLog.i("rawbench: finished")
        }
    }

    private fun runOn(device: UsbDevice, connection: UsbDeviceConnection) {
        val raw = connection.rawDescriptors ?: run { WebcamLog.e("rawbench: no descriptors"); return }
        val (modes, vsInterface) = parse(raw)
        WebcamLog.i("rawbench: VS interface=$vsInterface, MJPEG modes=${modes.joinToString { "f${it.formatIndex}/fr${it.frameIndex} ${it.width}x${it.height} intervals=${it.intervals}" }}")
        val mode = modes.firstOrNull { it.width == 1920 && it.height == 1080 } ?: modes.firstOrNull()
        if (mode == null || vsInterface < 0) { WebcamLog.e("rawbench: no MJPEG mode or VS interface found"); return }

        var usbInterface = (0 until device.interfaceCount).map { device.getInterface(it) }
            .firstOrNull { it.id == vsInterface && it.alternateSetting == 0 }
        if (usbInterface == null) { WebcamLog.e("rawbench: interface object missing"); return }
        val endpoints = (0 until usbInterface.endpointCount).map { usbInterface!!.getEndpoint(it) }
        WebcamLog.i("rawbench: alt0 endpoints=${endpoints.map { "addr=0x%02X type=${it.type} max=${it.maxPacketSize}".format(it.address) }}")
        val bulkIn = endpoints.firstOrNull { it.type == UsbConstants.USB_ENDPOINT_XFER_BULK && it.direction == UsbConstants.USB_DIR_IN }
        if (bulkIn == null) { WebcamLog.e("rawbench: no bulk-in endpoint on alt 0 (isochronous camera?), giving up"); return }

        val claimed = connection.claimInterface(usbInterface, true)
        WebcamLog.i("rawbench: claimInterface -> $claimed")
        if (!claimed) return

        val interval = mode.intervals.minByOrNull { kotlin.math.abs(it - 333_333) } ?: mode.defaultInterval
        val probe = ByteArray(34)
        val got = connection.controlTransfer(0xA1, 0x81, 0x0100, vsInterface, probe, probe.size, 1000)
        WebcamLog.i("rawbench: GET_CUR probe -> $got bytes")
        val len = if (got in 26..34) got else 26
        val out = probe.copyOf(len)
        out[0] = 1; out[1] = 0                       // bmHint: dwFrameInterval is fixed
        out[2] = mode.formatIndex.toByte()
        out[3] = mode.frameIndex.toByte()
        putInt(out, 4, interval)
        val setProbe = connection.controlTransfer(0x21, 0x01, 0x0100, vsInterface, out, len, 1000)
        val back = ByteArray(34)
        val gotBack = connection.controlTransfer(0xA1, 0x81, 0x0100, vsInterface, back, back.size, 1000)
        val maxFrame = readInt(back, 18)
        val maxPayload = readInt(back, 22)
        WebcamLog.i("rawbench: SET_CUR probe -> $setProbe, GET_CUR -> $gotBack, format=${back[2]} frame=${back[3]} interval=${readInt(back, 4)} maxFrameSize=$maxFrame maxPayload=$maxPayload")
        val commitBytes = if (gotBack >= 26) back.copyOf(gotBack) else out
        val commit = connection.controlTransfer(0x21, 0x01, 0x0200, vsInterface, commitBytes, commitBytes.size, 1000)
        WebcamLog.i("rawbench: SET_CUR commit -> $commit (interval requested $interval)")
        if (commit < 0) { WebcamLog.e("rawbench: the camera refused the stream setup"); return }

        val buffer = ByteArray(maxOf(16 * 1024, minOf(maxPayload.coerceAtLeast(0), 1 shl 20)))
        val started = SystemClock.elapsedRealtime()
        var reads = 0; var bytes = 0L; var frames = 0; var timeouts = 0; var errors = 0
        var firstDataAt = -1L; var minRead = Int.MAX_VALUE; var maxRead = 0
        var frameBytes = 0; var logged = 0
        while (SystemClock.elapsedRealtime() - started < RUN_MS) {
            val n = connection.bulkTransfer(bulkIn, buffer, buffer.size, 500)
            if (n < 0) { if (firstDataAt < 0 || n != -1) errors++ else timeouts++; if (timeouts + errors > 40) break; continue }
            if (n == 0) continue
            if (firstDataAt < 0) { firstDataAt = SystemClock.elapsedRealtime() - started; WebcamLog.i("rawbench: first data after $firstDataAt ms") }
            reads++; bytes += n; minRead = minOf(minRead, n); maxRead = maxOf(maxRead, n); frameBytes += n
            val header = buffer[0].toInt() and 0xFF
            val info = if (n > 1) buffer[1].toInt() and 0xFF else 0
            if (logged < 6) { logged++; WebcamLog.i("rawbench: read #$reads n=$n headerLen=$header info=0x%02X first=%s".format(info, buffer.take(minOf(n, 16)).joinToString(" ") { "%02X".format(it) })) }
            if (info and 0x02 != 0) { frames++; frameBytes = 0 }   // end-of-frame bit
        }
        val ms = SystemClock.elapsedRealtime() - started
        WebcamLog.i("rawbench: RESULT in ${ms} ms: reads=$reads bytes=$bytes frames(EOF)=$frames timeouts=$timeouts errors=$errors readSize=$minRead..$maxRead firstDataMs=$firstDataAt")
        if (bytes == 0L) WebcamLog.w("rawbench: the camera sent no video data at all after commit")
        connection.releaseInterface(usbInterface)
    }

    private fun parse(d: ByteArray): Pair<List<Mode>, Int> {
        val modes = mutableListOf<Mode>()
        var i = 0
        var vsInterface = -1
        var inVs = false
        var formatIndex = -1
        while (i + 2 <= d.size) {
            val len = d[i].toInt() and 0xFF
            if (len < 2 || i + len > d.size) break
            val type = d[i + 1].toInt() and 0xFF
            if (type == 0x04 && len >= 9) {
                val cls = d[i + 5].toInt() and 0xFF; val sub = d[i + 6].toInt() and 0xFF
                inVs = cls == 0x0E && sub == 0x02
                if (inVs && vsInterface < 0) vsInterface = d[i + 2].toInt() and 0xFF
            } else if (type == 0x24 && inVs && len >= 4) {
                val sub = d[i + 2].toInt() and 0xFF
                if (sub == 0x06) formatIndex = d[i + 3].toInt() and 0xFF                      // VS_FORMAT_MJPEG
                else if (sub == 0x07 && formatIndex >= 0 && len >= 26) {                        // VS_FRAME_MJPEG
                    val count = d[i + 25].toInt() and 0xFF
                    val list = (0 until count).mapNotNull { k -> if (i + 26 + k * 4 + 4 <= i + len) readInt(d, i + 26 + k * 4) else null }
                    modes += Mode(formatIndex, d[i + 3].toInt() and 0xFF, readShort(d, i + 5), readShort(d, i + 7), list, readInt(d, i + 21))
                }
            }
            i += len
        }
        return modes to vsInterface
    }

    private fun readShort(d: ByteArray, o: Int) = (d[o].toInt() and 0xFF) or ((d[o + 1].toInt() and 0xFF) shl 8)
    private fun readInt(d: ByteArray, o: Int) =
        (d[o].toInt() and 0xFF) or ((d[o + 1].toInt() and 0xFF) shl 8) or ((d[o + 2].toInt() and 0xFF) shl 16) or ((d[o + 3].toInt() and 0xFF) shl 24)
    private fun putInt(d: ByteArray, o: Int, v: Int) { for (k in 0..3) d[o + k] = ((v shr (8 * k)) and 0xFF).toByte() }

    private companion object { const val RUN_MS = 4_000L }
}
