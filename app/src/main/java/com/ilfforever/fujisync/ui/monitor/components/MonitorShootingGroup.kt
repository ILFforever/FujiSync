package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.runtime.Composable
import com.ilfforever.fujisync.data.monitor.IntervalState
import com.ilfforever.fujisync.data.monitor.MonitorPrefs
import com.ilfforever.fujisync.ui.monitor.PhoneRecording

/** What the Shooting group can change and start. */
internal class MonitorShootingActions(
    val onPrefs: ((MonitorPrefs) -> MonitorPrefs) -> Unit,
    val onStartInterval: () -> Unit,
    val onStopInterval: () -> Unit,
    val onBracket: () -> Unit,
    val onStartRecording: () -> Unit,
    val onStopRecording: () -> Unit,
)

/**
 * The Shooting group of the Monitor settings (tether only): interval shots, an exposure bracket,
 * and recording the live picture to the phone. Interval and bracket press the camera's shutter
 * as the shutter button here does; the bracket also steps exposure compensation and puts it back.
 */
@Composable
internal fun MonitorShootingGroup(
    prefs: MonitorPrefs,
    interval: IntervalState,
    recording: PhoneRecording,
    movieMode: Boolean,
    actions: MonitorShootingActions,
) {
    val change = actions.onPrefs
    if (movieMode) {
        SettingsNote("Interval and bracket shooting are for stills. Switch the camera to stills to use them.")
    } else {
        SettingsSection("Interval") {
            ToolChoiceRow("Every", MonitorPrefs.INTERVAL_SECONDS, prefs.intervalSeconds, { "${it}s" }) { v ->
                change { it.copy(intervalSeconds = v) }
            }
            ToolDivider()
            ToolChoiceRow("Shots", MonitorPrefs.INTERVAL_SHOTS, prefs.intervalShots, { if (it == 0) "No limit" else "$it" }) { v ->
                change { it.copy(intervalShots = v) }
            }
            ToolDivider()
            SettingsInfoRow(
                label = intervalLine(interval),
                value = null,
                action = if (interval.running) "Stop" else "Start",
                onAction = if (interval.running) actions.onStopInterval else actions.onStartInterval,
            )
        }
        SettingsNote("The first shot goes at once. Leave enough time between shots for the camera to save each one.")

        SettingsSection("Bracket") {
            ToolChoiceRow("Frames", MonitorPrefs.BRACKET_FRAMES, prefs.bracketFrames, { "$it" }) { v ->
                change { it.copy(bracketFrames = v) }
            }
            ToolDivider()
            ToolChoiceRow("Step", MonitorPrefs.BRACKET_STEPS, prefs.bracketStepThirds, ::stepName) { v ->
                change { it.copy(bracketStepThirds = v) }
            }
            ToolDivider()
            SettingsInfoRow(label = "Shoot the bracket", value = null, action = "Shoot", onAction = actions.onBracket)
        }
        SettingsNote(
            "Shoots the metered frame, then under and over, by stepping the camera's exposure " +
                "compensation, and sets it back after. The picture pauses while it runs.",
        )
    }

    SettingsSection("Record to phone") {
        SettingsInfoRow(
            label = if (recording.active) "Recording the live picture" else "Record the live picture",
            value = null,
            action = if (recording.active) "Stop" else "Start",
            onAction = if (recording.active) actions.onStopRecording else actions.onStartRecording,
        )
    }
    SettingsNote(
        "Saves what the monitor shows as an MP4 in Movies/FujiSync, without sound. It is only as " +
            "sharp as live view, so treat it as a reference and keep the camera's own file as the master.",
    )
    recording.message?.let { SettingsNote(it) }
}

private fun intervalLine(state: IntervalState): String = when {
    !state.running && state.taken > 0 -> "Last run took ${state.taken}"
    !state.running -> "Interval shooting"
    state.total == 0 -> "Shot ${state.taken}, next in ${state.nextIn}s"
    else -> "Shot ${state.taken} of ${state.total}, next in ${state.nextIn}s"
}

private fun stepName(thirds: Int): String = when (thirds) {
    3 -> "1 stop"
    else -> "$thirds/3"
}
