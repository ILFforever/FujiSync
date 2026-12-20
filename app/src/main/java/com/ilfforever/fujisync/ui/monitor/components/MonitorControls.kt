package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.TetherExposureControl
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.monitor.MonitorSource
import com.ilfforever.fujisync.ui.monitor.MonitorUiState
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * What sits under the picture in portrait. Tether: shutter and AF bar (with the last shot beside
 * the shutter), tappable camera readouts, then rows for the tools, live view, shooting,
 * copying and stream details. Webcam: rows for the tools, picture size and stream details.
 * Every row opens the Monitor settings at its group, over the picture, so the picture keeps
 * the middle.
 */
@Composable
internal fun MonitorControls(
    state: MonitorUiState,
    toolsSummary: String,
    copyingSummary: String,
    shootingSummary: String,
    onOpenSettings: (MonitorSettingsGroup) -> Unit,
    onShutter: () -> Unit = {},
    onToggleRecord: () -> Unit = {},
    onAf: () -> Unit = {},
    onExposureClick: (TetherExposureControl) -> Unit = {},
    lastShot: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val tether = state.source == MonitorSource.Tether
    val active = state.active
    val fps = state.stats?.takeIf { it.frames > 1 }?.let { "%.1f fps".format(it.fps) }
    val lv = state.liveViewSettings
    val liveViewSummary = listOfNotNull(lv.size?.label, lv.quality?.label).joinToString(" and ").ifEmpty { null }

    Column(modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
        if (tether) {
            MonitorShutterBar(
                movieMode = state.readouts.movieMode,
                isRecording = state.readouts.isRecording,
                recordingElapsed = state.readouts.recordingElapsed,
                onShutter = onShutter,
                onToggleRecord = onToggleRecord,
                onAf = onAf,
                trailing = lastShot,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            MonitorReadouts(
                readouts = state.readouts,
                onControlClick = onExposureClick,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            )
        }
        Column(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(PanelLow)) {
            ControlRow(label = "Monitor tools", value = toolsSummary) { onOpenSettings(MonitorSettingsGroup.Tools) }
            RowDivider()
            if (tether) {
                ControlRow(label = "Live view", value = liveViewSummary) { onOpenSettings(MonitorSettingsGroup.Picture) }
                RowDivider()
                ControlRow(label = "Shooting", value = shootingSummary) { onOpenSettings(MonitorSettingsGroup.Shooting) }
                RowDivider()
                ControlRow(label = "Copying", value = copyingSummary) { onOpenSettings(MonitorSettingsGroup.Copying) }
            } else {
                ControlRow(label = "Picture size", value = active?.let { "${groupName(it)} at ${it.fps} fps" }) {
                    onOpenSettings(MonitorSettingsGroup.Picture)
                }
            }
            RowDivider()
            ControlRow(label = "Stream details", value = fps) { onOpenSettings(MonitorSettingsGroup.Details) }
        }
        Text(
            text = "Turn the phone sideways for a bigger picture.",
            fontFamily = SansFamily,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = TextDim,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
    }
}

@Composable
private fun RowDivider() {
    Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
}

@Composable
private fun ControlRow(label: String, value: String?, onClick: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .then(if (onClick != null) Modifier.clickable(onClickLabel = "Open $label", onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        Text(value ?: "Waiting", fontFamily = SansFamily, fontSize = 14.sp, color = if (value != null) TextMuted else TextDim)
        if (onClick != null) {
            Icon(IconChevronRight, contentDescription = null, tint = TextDim, modifier = Modifier.padding(start = 8.dp).size(14.dp))
        }
    }
}
