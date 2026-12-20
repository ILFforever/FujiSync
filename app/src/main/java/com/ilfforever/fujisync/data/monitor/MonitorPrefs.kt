package com.ilfforever.fujisync.data.monitor

import android.content.Context

/** The Monitor page's own settings, apart from the tools: copying, the screen, and shooting. */
data class MonitorPrefs(
    /** Copy each still to the phone as it is taken. */
    val copyShots: Boolean = true,
    /** Copy each clip once recording stops. Off by default: clips are large and may not come over. */
    val copyClips: Boolean = false,
    val keepScreenOn: Boolean = true,
    /** Seconds between interval shots. */
    val intervalSeconds: Int = 5,
    /** Shots in an interval run; 0 keeps going until stopped. */
    val intervalShots: Int = 20,
    val bracketFrames: Int = 3,
    /** Thirds of a stop between bracket frames. */
    val bracketStepThirds: Int = 3,
) {
    companion object {
        val INTERVAL_SECONDS = listOf(2, 5, 10, 30, 60)
        val INTERVAL_SHOTS = listOf(10, 20, 50, 100, 0)
        val BRACKET_FRAMES = listOf(3, 5)
        val BRACKET_STEPS = listOf(1, 2, 3)
    }
}

/** Keeps [MonitorPrefs] between visits to the page. */
class MonitorPrefsStore(context: Context) {
    private val prefs = context.getSharedPreferences("monitor_prefs", Context.MODE_PRIVATE)

    fun load(): MonitorPrefs {
        val d = MonitorPrefs()
        return MonitorPrefs(
            copyShots = prefs.getBoolean(COPY_SHOTS, d.copyShots),
            copyClips = prefs.getBoolean(COPY_CLIPS, d.copyClips),
            keepScreenOn = prefs.getBoolean(KEEP_SCREEN_ON, d.keepScreenOn),
            intervalSeconds = prefs.getInt(INTERVAL_SECONDS, d.intervalSeconds).takeIf { it in MonitorPrefs.INTERVAL_SECONDS } ?: d.intervalSeconds,
            intervalShots = prefs.getInt(INTERVAL_SHOTS, d.intervalShots).takeIf { it in MonitorPrefs.INTERVAL_SHOTS } ?: d.intervalShots,
            bracketFrames = prefs.getInt(BRACKET_FRAMES, d.bracketFrames).takeIf { it in MonitorPrefs.BRACKET_FRAMES } ?: d.bracketFrames,
            bracketStepThirds = prefs.getInt(BRACKET_STEP, d.bracketStepThirds).takeIf { it in MonitorPrefs.BRACKET_STEPS } ?: d.bracketStepThirds,
        )
    }

    fun save(value: MonitorPrefs) {
        prefs.edit()
            .putBoolean(COPY_SHOTS, value.copyShots)
            .putBoolean(COPY_CLIPS, value.copyClips)
            .putBoolean(KEEP_SCREEN_ON, value.keepScreenOn)
            .putInt(INTERVAL_SECONDS, value.intervalSeconds)
            .putInt(INTERVAL_SHOTS, value.intervalShots)
            .putInt(BRACKET_FRAMES, value.bracketFrames)
            .putInt(BRACKET_STEP, value.bracketStepThirds)
            .apply()
    }

    private companion object {
        const val COPY_SHOTS = "copy_shots"
        const val COPY_CLIPS = "copy_clips"
        const val KEEP_SCREEN_ON = "keep_screen_on"
        const val INTERVAL_SECONDS = "interval_seconds"
        const val INTERVAL_SHOTS = "interval_shots"
        const val BRACKET_FRAMES = "bracket_frames"
        const val BRACKET_STEP = "bracket_step_thirds"
    }
}
