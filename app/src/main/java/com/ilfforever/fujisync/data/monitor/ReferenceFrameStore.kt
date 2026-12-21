package com.ilfforever.fujisync.data.monitor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

/**
 * Keeps the one saved reference frame for shot matching, in the app's own files, so it is still
 * there on the next visit to the Monitor page (to match a setup from yesterday). Call from a
 * background thread.
 */
class ReferenceFrameStore(context: Context) {
    private val file = File(context.filesDir, "monitor_reference.jpg")

    fun load(): Bitmap? = if (file.exists()) runCatching { BitmapFactory.decodeFile(file.path) }.getOrNull() else null

    fun save(frame: Bitmap): Boolean = runCatching {
        file.outputStream().use { frame.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) }
    }.getOrDefault(false)

    fun clear() {
        file.delete()
    }

    private companion object {
        const val QUALITY = 92
    }
}
