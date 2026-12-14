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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.LiveViewQuality
import com.ilfforever.fujisync.data.tether.LiveViewSize
import com.ilfforever.fujisync.data.tether.TetherExposureControl
import com.ilfforever.fujisync.data.uvc.UvcStreamOption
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
 * What sits under the picture in portrait. Tether: shutter and AF bar, tappable exposure
 * readouts, then the Monitor tools, live view quality and stream details rows. Webcam: Monitor
 * tools, picture size and stream details rows. Rows open sheets, so the picture keeps the middle.
 */
@Composable
internal fun MonitorControls(
    state: MonitorUiState,
    toolsSummary: String,
    onOpenTools: () -> Unit,
    onChoose: (UvcStreamOption) -> Unit,
    onRawTest: () -> Unit = {},
    onShutter: () -> Unit = {},
    onToggleRecord: () -> Unit = {},
    onAf: () -> Unit = {},
    onExposureClick: (TetherExposureControl) -> Unit = {},
    onSelectLiveViewSize: (LiveViewSize) -> Unit = {},
    onSelectLiveViewQuality: (LiveViewQuality) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var sizesOpen by rememberSaveable { mutableStateOf(false) }
    var liveViewOpen by rememberSaveable { mutableStateOf(false) }
    var detailsOpen by rememberSaveable { mutableStateOf(false) }
    val tether = state.source == MonitorSource.Tether
    val active = state.active
    val fps = state.stats?.takeIf { it.frames > 1 }?.let { "%.1f fps".format(it.fps) }
    val lv = state.liveViewSettings
    val hasLiveViewPicker = tether && (lv.sizeSupported || lv.qualitySupported)
    val liveViewSummary = listOfNotNull(lv.size?.label, lv.quality?.label).joinToString(" · ").ifEmpty { null }

    Column(modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
        if (tether) {
            MonitorShutterBar(
                movieMode = state.readouts.movieMode,
                isRecording = state.readouts.isRecording,
                recordingElapsed = state.readouts.recordingElapsed,
                onShutter = onShutter,
                onToggleRecord = onToggleRecord,
                onAf = onAf,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            MonitorReadouts(
                readouts = state.readouts,
                onControlClick = onExposureClick,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            )
        }
        Column(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(PanelLow)) {
            ControlRow(label = "Monitor tools", value = toolsSummary, onClick = onOpenTools)
            Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
            if (!tether) {
                ControlRow(
                    label = "Picture size",
                    value = active?.let { "${groupName(it)} at ${it.fps} fps" },
                    onClick = if (state.options.size > 1) ({ sizesOpen = true }) else null,
                )
                Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
            } else if (hasLiveViewPicker) {
                ControlRow(
                    label = "Live view quality",
                    value = liveViewSummary,
                    onClick = { liveViewOpen = true },
                )
                Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
            }
            ControlRow(label = "Stream details", value = fps, onClick = { detailsOpen = true })
            if (!tether) {
                Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
                ControlRow(label = "Raw USB test", value = "Tap to run", onClick = onRawTest)
            }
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

    if (sizesOpen) {
        MonitorSizeSheet(
            options = state.options,
            active = active,
            onChoose = {
                sizesOpen = false
                onChoose(it)
            },
            onDismiss = { sizesOpen = false },
        )
    }
    if (liveViewOpen) {
        MonitorLiveViewSheet(
            settings = lv,
            onSelectSize = onSelectLiveViewSize,
            onSelectQuality = onSelectLiveViewQuality,
            onDismiss = { liveViewOpen = false },
        )
    }
    if (detailsOpen) {
        MonitorStatsSheet(rows = streamDetailRows(state), onDismiss = { detailsOpen = false })
    }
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
