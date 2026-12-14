package com.ilfforever.fujisync.data.monitor

import android.content.Context

/** The Monitor page's own settings, apart from the tools: copying, and keeping the screen on. */
data class MonitorPrefs(
    /** Copy each still to the phone as it is taken. */
    val copyShots: Boolean = true,
    /** Copy each clip once recording stops. Off by default: clips are large and may not come over. */
    val copyClips: Boolean = false,
    val keepScreenOn: Boolean = true,
)

/** Keeps [MonitorPrefs] between visits to the page. */
class MonitorPrefsStore(context: Context) {
    private val prefs = context.getSharedPreferences("monitor_prefs", Context.MODE_PRIVATE)

    fun load(): MonitorPrefs {
        val d = MonitorPrefs()
        return MonitorPrefs(
            copyShots = prefs.getBoolean(COPY_SHOTS, d.copyShots),
            copyClips = prefs.getBoolean(COPY_CLIPS, d.copyClips),
            keepScreenOn = prefs.getBoolean(KEEP_SCREEN_ON, d.keepScreenOn),
        )
    }

    fun save(value: MonitorPrefs) {
        prefs.edit()
            .putBoolean(COPY_SHOTS, value.copyShots)
            .putBoolean(COPY_CLIPS, value.copyClips)
            .putBoolean(KEEP_SCREEN_ON, value.keepScreenOn)
            .apply()
    }

    private companion object {
        const val COPY_SHOTS = "copy_shots"
        const val COPY_CLIPS = "copy_clips"
        const val KEEP_SCREEN_ON = "keep_screen_on"
    }
}
