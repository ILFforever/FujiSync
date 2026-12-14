package com.ilfforever.fujisync.data.uvc

import android.content.Context
import android.util.Log
import com.ilfforever.fujisync.capture.CaptureDiag

/**
 * Logging for the Fuji webcam path. Every line goes to logcat under the tag [TAG] and, once
 * [init] has been called, into the app's own diagnostic log as well. The second copy matters
 * because the camera sits on the phone's only USB port, so adb is usually not attached while
 * testing; read it afterwards under Developer tools > Scan diagnostic log.
 */
object WebcamLog {
    const val TAG = "FujiWebcam"

    @Volatile private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun d(message: String) = write(Log.DEBUG, message, null)

    fun i(message: String) = write(Log.INFO, message, null)

    fun w(message: String, error: Throwable? = null) = write(Log.WARN, message, error)

    fun e(message: String, error: Throwable? = null) = write(Log.ERROR, message, error)

    private fun write(level: Int, message: String, error: Throwable?) {
        Log.println(level, TAG, message + (error?.let { "\n" + Log.getStackTraceString(it) } ?: ""))
        val context = appContext ?: return
        val tag = when (level) {
            Log.ERROR -> "ERROR"
            Log.WARN -> "WARN"
            else -> "info"
        }
        val tail = error?.let { " [${it.javaClass.simpleName}: ${it.message}]" }.orEmpty()
        runCatching { CaptureDiag.log(context, "webcam $tag: $message$tail") }
    }
}
