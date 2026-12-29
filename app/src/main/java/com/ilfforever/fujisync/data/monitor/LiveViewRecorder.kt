package com.ilfforever.fujisync.data.monitor

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Rect
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.view.Surface
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** A finished recording: its file name and where the user finds it, in words. */
data class SavedRecording(val name: String, val location: String)

/**
 * Records the tether live view to an MP4 on the phone, as a reference copy of what the monitor
 * showed. It is only as sharp and as smooth as live view itself (a few hundred pixels across,
 * at the rate frames arrive), so the camera's own file stays the master. No sound.
 *
 * Frames are drawn into an H.264 encoder's input surface, which stamps each one as it arrives,
 * so an uneven frame rate plays back at the speed it was shot. Not thread safe: one caller
 * starts it, feeds frames and stops it, in turn.
 */
class LiveViewRecorder(private val context: Context) {
    private var codec: MediaCodec? = null
    private var surface: Surface? = null
    private var muxer: MediaMuxer? = null
    private var output: Output? = null
    private var track = -1
    private var muxing = false
    private var width = 0
    private var height = 0
    private val info = MediaCodec.BufferInfo()
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)

    val recording: Boolean get() = codec != null

    /** Starts a recording sized to the first frame. Throws if the phone cannot encode or save it. */
    fun start(frameWidth: Int, frameHeight: Int) {
        if (recording) return
        // Encoders want sizes in steps of 16; a few pixels off the edge are dropped.
        width = (frameWidth / 16 * 16).coerceAtLeast(16)
        height = (frameHeight / 16 * 16).coerceAtLeast(16)
        val format = MediaFormat.createVideoFormat(MIME, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, (width * height * 6).coerceIn(1_000_000, 12_000_000))
            setInteger(MediaFormat.KEY_FRAME_RATE, 30)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        val encoder = MediaCodec.createEncoderByType(MIME)
        try {
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            surface = encoder.createInputSurface()
            encoder.start()
            val out = Output.open(context, fileName())
            output = out
            muxer = MediaMuxer(out.descriptor.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            codec = encoder
        } catch (e: Exception) {
            runCatching { encoder.release() }
            release(keep = false)
            throw e
        }
    }

    /** Adds one live view frame, scaled to the size the recording started at. */
    fun addFrame(frame: Bitmap) {
        val target = surface ?: return
        val canvas = target.lockHardwareCanvas()
        try {
            canvas.drawBitmap(frame, null, Rect(0, 0, width, height), paint)
        } finally {
            target.unlockCanvasAndPost(canvas)
        }
        drain(endOfStream = false)
    }

    /** Finishes the file and puts it in the gallery. Null when no frame was recorded. */
    fun stop(): SavedRecording? {
        val encoder = codec ?: return null
        var saved: SavedRecording? = null
        try {
            encoder.signalEndOfInputStream()
            drain(endOfStream = true)
            if (muxing) {
                muxer?.stop()
                saved = output?.let { SavedRecording(it.name, it.location) }
            }
        } finally {
            release(keep = saved != null)
        }
        return saved
    }

    /** Moves encoded frames from the encoder into the file. At the end, waits for the last one. */
    private fun drain(endOfStream: Boolean) {
        val encoder = codec ?: return
        var idleTries = 0
        while (true) {
            val index = encoder.dequeueOutputBuffer(info, if (endOfStream) DRAIN_WAIT_US else 0L)
            when {
                index == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream || ++idleTries > MAX_IDLE_TRIES) return
                }
                index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    val mux = muxer ?: return
                    track = mux.addTrack(encoder.outputFormat)
                    mux.start()
                    muxing = true
                }
                index >= 0 -> {
                    val data = encoder.getOutputBuffer(index)
                    val isConfig = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
                    if (data != null && muxing && !isConfig && info.size > 0) {
                        data.position(info.offset)
                        data.limit(info.offset + info.size)
                        muxer?.writeSampleData(track, data, info)
                    }
                    encoder.releaseOutputBuffer(index, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return
                }
            }
        }
    }

    private fun release(keep: Boolean) {
        runCatching { codec?.stop() }
        runCatching { codec?.release() }
        runCatching { surface?.release() }
        runCatching { muxer?.release() }
        output?.let { if (keep) it.commit() else it.abort() }
        codec = null
        surface = null
        muxer = null
        output = null
        track = -1
        muxing = false
    }

    private fun fileName(): String =
        "FUJISYNC_LV_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT).format(Date()) + ".mp4"

    /** Where the file is written: Movies/FujiSync on Android 10 and later, the app's folder before. */
    private class Output(
        val name: String,
        val location: String,
        val descriptor: ParcelFileDescriptor,
        private val onCommit: () -> Unit,
        private val onAbort: () -> Unit,
    ) {
        fun commit() {
            runCatching { descriptor.close() }
            runCatching { onCommit() }
        }

        fun abort() {
            runCatching { descriptor.close() }
            runCatching { onAbort() }
        }

        companion object {
            fun open(context: Context, name: String): Output {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val resolver = context.contentResolver
                    val folder = "${Environment.DIRECTORY_MOVIES}/$FOLDER"
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                        put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                    val collection = MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    val uri: Uri = resolver.insert(collection, values)
                        ?: throw IllegalStateException("The phone would not make a new video file.")
                    val pfd = resolver.openFileDescriptor(uri, "rw") ?: run {
                        resolver.delete(uri, null, null)
                        throw IllegalStateException("The new video file could not be opened.")
                    }
                    return Output(
                        name = name,
                        location = folder,
                        descriptor = pfd,
                        onCommit = { resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null) },
                        onAbort = { resolver.delete(uri, null, null) },
                    )
                }
                val base = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
                val file = File(File(base, FOLDER).apply { mkdirs() }, name)
                val pfd = ParcelFileDescriptor.open(
                    file,
                    ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE,
                )
                return Output(name, "FujiSync app folder", pfd, onCommit = {}, onAbort = { file.delete() })
            }
        }
    }

    private companion object {
        const val MIME = MediaFormat.MIMETYPE_VIDEO_AVC
        const val FOLDER = "FujiSync"
        const val DRAIN_WAIT_US = 10_000L
        /** About a second of waiting for the encoder's last frames before giving up. */
        const val MAX_IDLE_TRIES = 100
    }
}
