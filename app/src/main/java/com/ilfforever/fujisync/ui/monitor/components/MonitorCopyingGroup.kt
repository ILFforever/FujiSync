package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.runtime.Composable
import com.ilfforever.fujisync.data.tether.TetherShotState
import com.ilfforever.fujisync.ui.theme.Danger

/** What the Copying group can change. */
internal class MonitorCopyingActions(
    val onCopyShots: (Boolean) -> Unit,
    val onCopyClips: (Boolean) -> Unit,
    val onShowCopied: () -> Unit,
)

/**
 * The Copying group of the Monitor settings (tether only): whether new stills and clips come
 * over to the phone as they are taken, and what has come over so far. Clips are off by default:
 * they are large, and the camera may not hand them over while tethered.
 */
@Composable
internal fun MonitorCopyingGroup(
    copyShots: Boolean,
    copyClips: Boolean,
    copied: TetherShotState,
    actions: MonitorCopyingActions,
) {
    SettingsSection("Stills") {
        ToolSwitchRow("Copy each shot as you take it", copyShots) { actions.onCopyShots(!copyShots) }
    }
    SettingsNote("Shots go to Pictures/FujiSync. The picture pauses for a moment while each file comes over.")

    SettingsSection("Movies") {
        ToolSwitchRow("Copy each clip when you stop", copyClips) { actions.onCopyClips(!copyClips) }
    }
    SettingsNote(
        "Clips go to Movies/FujiSync. A minute of 4K ProRes is about 5 GB, files over 4 GB can't come " +
            "over, and the camera may not hand clips over at all while tethered.",
    )

    SettingsSection("This session") {
        val count = copied.shots.size
        SettingsInfoRow(
            label = "Copied to the phone",
            value = if (count == 1) "1 file" else "$count files",
            action = if (count > 0) "Show" else null,
            onAction = actions.onShowCopied,
        )
    }
    copied.error?.let { SettingsNote(it, color = Danger) }
}
