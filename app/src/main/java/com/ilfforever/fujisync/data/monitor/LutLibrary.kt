package com.ilfforever.fujisync.data.monitor

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

/**
 * The .cube LUTs the user brought in for previews, kept as copies in the app's own files so
 * they stay after the original moves. Call from a background thread.
 */
class LutLibrary(private val context: Context) {
    private val folder: File get() = File(context.filesDir, "luts").apply { mkdirs() }

    fun names(): List<String> =
        folder.listFiles { f -> f.isFile && f.name.endsWith(EXTENSION, ignoreCase = true) }
            ?.map { it.name }
            ?.sortedBy { it.lowercase() }
            .orEmpty()

    fun load(name: String): Result<CubeLut> = runCatching {
        CubeLut.parse(file(name).readText()).getOrThrow()
    }

    /** Copies a picked file in after checking that it parses. Returns the name it was kept under. */
    fun import(uri: Uri): Result<String> = runCatching {
        val resolver = context.contentResolver
        val size = resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst() && !c.isNull(0)) c.getLong(0) else null
        }
        require(size == null || size <= MAX_BYTES) { "That file is too big for a LUT." }
        val bytes = resolver.openInputStream(uri)?.use { it.readAtMost(MAX_BYTES + 1) }
            ?: throw IllegalArgumentException("The file could not be opened.")
        require(bytes.size <= MAX_BYTES) { "That file is too big for a LUT." }
        val text = bytes.toString(Charsets.UTF_8)
        CubeLut.parse(text).getOrThrow()
        val name = uniqueName(displayName(uri))
        file(name).writeText(text)
        name
    }

    fun delete(name: String) {
        file(name).delete()
    }

    private fun displayName(uri: Uri): String {
        val raw = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst() && !c.isNull(0)) c.getString(0) else null
        } ?: "LUT"
        val base = raw.substringBeforeLast('.').replace(Regex("[^A-Za-z0-9 ._-]"), "_").trim().take(60).ifBlank { "LUT" }
        return base + EXTENSION
    }

    private fun uniqueName(wanted: String): String {
        if (!file(wanted).exists()) return wanted
        val base = wanted.removeSuffix(EXTENSION)
        var i = 2
        while (file("$base $i$EXTENSION").exists()) i++
        return "$base $i$EXTENSION"
    }

    /** Only plain names inside the folder, never a path. */
    private fun file(name: String): File {
        require(name == File(name).name && !name.startsWith(".")) { "Not a LUT name." }
        return File(folder, name)
    }

    /** Reads up to [limit] bytes, so a huge file is turned down without loading it all. */
    private fun java.io.InputStream.readAtMost(limit: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(64 * 1024)
        while (out.size() < limit) {
            val read = read(buffer, 0, minOf(buffer.size, limit - out.size()))
            if (read < 0) break
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private companion object {
        const val EXTENSION = ".cube"
        const val MAX_BYTES = 16 * 1024 * 1024
    }
}
