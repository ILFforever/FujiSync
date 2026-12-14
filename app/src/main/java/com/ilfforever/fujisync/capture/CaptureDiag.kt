package com.ilfforever.fujisync.capture

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CaptureDiag {
    private const val PREFS = "capture_diag"
    private const val KEY = "log"
    private const val MAX_LINES = 400
    private val fmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    fun log(context: Context, msg: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY, "") ?: ""
        val line = "[${fmt.format(Date())}] $msg"
        val lines = (if (existing.isBlank()) line else "$existing\n$line").lines()
        prefs.edit().putString(KEY, lines.takeLast(MAX_LINES).joinToString("\n")).apply()
    }

    fun read(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "") ?: ""

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply()
    }
}
