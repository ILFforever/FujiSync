package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.LiveViewQuality
import com.ilfforever.fujisync.data.tether.LiveViewSize
import com.ilfforever.fujisync.data.tether.TetherLiveViewSettings
import com.ilfforever.fujisync.data.uvc.UvcFrameFormat
import com.ilfforever.fujisync.data.uvc.UvcStreamOption
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** What the Picture group can change. */
internal class MonitorPictureActions(
    val onLiveViewSize: (LiveViewSize) -> Unit,
    val onLiveViewQuality: (LiveViewQuality) -> Unit,
    val onWebcamSize: (UvcStreamOption) -> Unit,
    val onKeepScreenOn: (Boolean) -> Unit,
)

/**
 * The Picture group of the Monitor settings. Tether: live view frame size and JPEG quality, as
 * the camera offers them. Webcam: the sizes the camera offers, grouped by size. Either way, the
 * switch that keeps the phone's screen on while the page is open.
 */
@Composable
internal fun MonitorPictureGroup(
    tether: Boolean,
    liveView: TetherLiveViewSettings,
    webcamOptions: List<UvcStreamOption>,
    webcamActive: UvcStreamOption?,
    keepScreenOn: Boolean,
    actions: MonitorPictureActions,
) {
    if (tether) {
        if (liveView.sizeSupported || liveView.qualitySupported) {
            SettingsSection("Live view") {
                if (liveView.sizeSupported) {
                    ToolChoiceRow("Size", liveView.availableSizes, liveView.size, { it?.label.orEmpty() }) { size ->
                        size?.let(actions.onLiveViewSize)
                    }
                }
                if (liveView.sizeSupported && liveView.qualitySupported) ToolDivider()
                if (liveView.qualitySupported) {
                    ToolChoiceRow("Quality", liveView.availableQualities, liveView.quality, { it?.label.orEmpty() }) { quality ->
                        quality?.let(actions.onLiveViewQuality)
                    }
                }
            }
            SettingsNote("Larger frames look sharper; smaller frames run faster over USB. The picture restarts for a moment after a change.")
        } else {
            SettingsNote("This camera does not offer a choice of live view size or quality.")
        }
    } else if (webcamOptions.size > 1) {
        SettingsNote("Sizes the camera offers. 1080p is the safe choice over USB.")
        webcamOptions.groupBy { groupName(it) }.forEach { (name, group) ->
            SettingsSection(name) {
                group.forEachIndexed { index, option ->
                    SizeRow(
                        option = option,
                        selected = option == webcamActive,
                        last = index == group.lastIndex,
                        onClick = { actions.onWebcamSize(option) },
                    )
                }
            }
        }
    }

    SettingsSection("Screen") {
        ToolSwitchRow("Keep the screen on", keepScreenOn) { actions.onKeepScreenOn(!keepScreenOn) }
    }
}

/** "1080p", "4K", or "W × H" for an unusual size; YUYV sizes say so. */
internal fun groupName(option: UvcStreamOption): String {
    val size = when {
        option.width == 3840 && option.height == 2160 -> "4K"
        option.height in setOf(2160, 1440, 1080, 720, 480) && option.width * 9 == option.height * 16 -> "${option.height}p"
        else -> option.sizeLabel
    }
    return if (option.format == UvcFrameFormat.Mjpeg) size else "$size ${option.format.label}"
}

@Composable
private fun SizeRow(option: UvcStreamOption, selected: Boolean, last: Boolean, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().height(44.dp).clickable(onClick = onClick).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = option.sizeLabel,
                fontFamily = SansFamily,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                fontSize = 15.sp,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Text("${option.fps} fps", fontFamily = SansFamily, fontSize = 14.sp, color = TextMuted)
            Box(modifier = Modifier.padding(start = 12.dp).size(16.dp), contentAlignment = Alignment.Center) {
                if (selected) Icon(IconCheck, contentDescription = "In use", tint = Gold, modifier = Modifier.size(16.dp))
            }
        }
        if (!last) Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
    }
}
