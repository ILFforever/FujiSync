package com.ilfforever.fujisync.data.tether

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.ilfforever.fujisync.data.ptp.PtpObjectInfo
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

/** A shot being written. Call [commit] once the whole file is in, or [abort] to remove it. */
class PendingShotFile internal constructor(
    val displayName: String,
    /** Where the user finds it, in words: "Pictures/FujiSync" or the app's own folder. */
    val location: String,
    val stream: OutputStream,
    private val onCommit: () -> Unit,
    private val onAbort: () -> Unit,
    private val reopen: () -> InputStream?,
) {
    fun commit() {
        runCatching { stream.close() }
        onCommit()
    }

    fun abort() {
        runCatching { stream.close() }
        runCatching { onAbort() }
    }

    /** Reads the saved file back, for the preview. Null if it can no longer be opened. */
    fun openSaved(): InputStream? = runCatching { reopen() }.getOrNull()
}

/**
 * Saves tethered shots and clips on the phone. On Android 10 and later stills go to
 * Pictures/FujiSync and clips to Movies/FujiSync, where the gallery shows them, with no storage
 * permission needed. On older versions, or for a file type the gallery refuses, they go to the
 * app's own folder instead.
 */
class TetherShotStore(private val context: Context) {

    fun open(info: PtpObjectInfo): PendingShotFile {
        val name = info.filename.ifBlank { "FUJISYNC_${System.currentTimeMillis()}" }
        val mime = mimeFor(info)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && mime != null) {
            runCatching { openInGallery(name, mime, isVideo = mime.startsWith("video/")) }.getOrNull()?.let { return it }
        }
        return openInAppFolder(name)
    }

    private fun openInGallery(name: String, mime: String, isVideo: Boolean): PendingShotFile? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val resolver = context.contentResolver
        val collection = if (isVideo) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        }
        val folder = "${if (isVideo) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES}/$FOLDER"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri: Uri = resolver.insert(collection, values) ?: return null
        val stream = resolver.openOutputStream(uri) ?: run {
            resolver.delete(uri, null, null)
            return null
        }
        return PendingShotFile(
            displayName = name,
            location = folder,
            stream = stream.buffered(STREAM_BUFFER_BYTES),
            onCommit = {
                val done = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
                resolver.update(uri, done, null, null)
            },
            onAbort = { resolver.delete(uri, null, null) },
            reopen = { resolver.openInputStream(uri) },
        )
    }

    private fun openInAppFolder(name: String): PendingShotFile {
        val base = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
        val folder = File(base, FOLDER).apply { mkdirs() }
        val file = uniqueFile(folder, name)
        return PendingShotFile(
            displayName = file.name,
            location = "FujiSync app folder",
            stream = FileOutputStream(file).buffered(STREAM_BUFFER_BYTES),
            onCommit = {},
            onAbort = { file.delete() },
            reopen = { FileInputStream(file) },
        )
    }

    private fun uniqueFile(folder: File, name: String): File {
        val first = File(folder, name)
        if (!first.exists()) return first
        val stem = name.substringBeforeLast('.')
        val ext = name.substringAfterLast('.', "")
        var n = 1
        while (true) {
            val candidate = File(folder, if (ext.isEmpty()) "$stem ($n)" else "$stem ($n).$ext")
            if (!candidate.exists()) return candidate
            n++
        }
    }

    private fun mimeFor(info: PtpObjectInfo): String? = when {
        info.isJpeg -> "image/jpeg"
        info.isRaf -> "image/x-fuji-raf"
        info.isHeif -> "image/heif"
        info.filename.endsWith(".MOV", ignoreCase = true) -> "video/quicktime"
        info.filename.endsWith(".MP4", ignoreCase = true) -> "video/mp4"
        else -> null
    }

    private companion object {
        const val FOLDER = "FujiSync"
        const val STREAM_BUFFER_BYTES = 256 * 1024
    }
}
