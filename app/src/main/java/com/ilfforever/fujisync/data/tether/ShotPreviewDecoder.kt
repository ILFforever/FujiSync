package com.ilfforever.fujisync.data.tether

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import com.ilfforever.fujisync.data.ptp.PtpObjectInfo
import java.io.InputStream
import java.nio.ByteBuffer

/**
 * Turns a saved shot into a screen-sized picture for the page. A JPEG is decoded straight from
 * the saved file, a RAF shows the full-size JPEG preview stored inside it, and a HEIF is decoded
 * on Android 9 and later. Every path samples down, so a 40 MP file never sits in memory whole.
 */
object ShotPreviewDecoder {

    /** Decodes a small JPEG, such as the thumbnail the camera answers GetThumb with. */
    fun decodeJpeg(bytes: ByteArray, maxEdge: Int = THUMB_EDGE): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds, maxEdge) }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    }.getOrNull()

    /**
     * Decodes the saved file. [open] must return a fresh stream on every call, because a JPEG is
     * read twice (size first, then pixels).
     */
    fun decodeSaved(info: PtpObjectInfo, fileSize: Long, open: () -> InputStream?, maxEdge: Int = LARGE_EDGE): Bitmap? =
        runCatching {
            when {
                info.isJpeg -> decodeJpegStream(open, maxEdge)
                info.isRaf -> readRafPreview(open, fileSize)?.let { decodeJpeg(it, maxEdge) }
                info.isHeif && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> decodeHeif(open, maxEdge)
                else -> null
            }
        }.getOrNull()

    private fun decodeJpegStream(open: () -> InputStream?, maxEdge: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds, maxEdge) }
        return open()?.use { BitmapFactory.decodeStream(it, null, options) }
    }

    private fun readRafPreview(open: () -> InputStream?, fileSize: Long): ByteArray? = open()?.use { input ->
        val header = input.readExactly(RafPreview.HEADER_BYTES) ?: return null
        val span = RafPreview.locate(header, fileSize) ?: return null
        if (!input.skipExactly(span.offset - RafPreview.HEADER_BYTES)) return null
        input.readExactly(span.length)
    }

    private fun decodeHeif(open: () -> InputStream?, maxEdge: Int): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        val bytes = open()?.use { it.readBytes() } ?: return null
        val source = ImageDecoder.createSource(ByteBuffer.wrap(bytes))
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val longest = maxOf(info.size.width, info.size.height)
            var sample = 1
            while (longest / (sample * 2) >= maxEdge) sample *= 2
            decoder.setTargetSampleSize(sample)
        }
    }

    private fun sampleSize(bounds: BitmapFactory.Options, maxEdge: Int): Int {
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (longest / (sample * 2) >= maxEdge) sample *= 2
        return sample
    }

    private fun InputStream.readExactly(count: Int): ByteArray? {
        val out = ByteArray(count)
        var filled = 0
        while (filled < count) {
            val read = read(out, filled, count - filled)
            if (read < 0) return null
            filled += read
        }
        return out
    }

    private fun InputStream.skipExactly(count: Long): Boolean {
        var left = count
        while (left > 0) {
            val skipped = skip(left)
            if (skipped <= 0) {
                if (read() < 0) return false
                left--
            } else {
                left -= skipped
            }
        }
        return true
    }

    private const val THUMB_EDGE = 320
    private const val LARGE_EDGE = 1600
}
