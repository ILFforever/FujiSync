package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.uvc.FeedStats
import com.ilfforever.fujisync.data.uvc.UvcDescriptorFormat
import com.ilfforever.fujisync.data.uvc.UvcStreamOption
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Under the picture in portrait: what is streaming, how it is doing, and the size picker.
 * The timing rows are there so a phone test can be checked against the Mac numbers.
 */
@Composable
internal fun MonitorDetails(
    modelName: String?,
    active: UvcStreamOption?,
    options: List<UvcStreamOption>,
    wireFormats: List<UvcDescriptorFormat>,
    stats: FeedStats?,
    onChoose: (UvcStreamOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(
            text = "For framing only. The picture runs a little behind the camera.",
            fontFamily = SansFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextMuted,
            modifier = Modifier.padding(top = 14.dp, bottom = 18.dp),
        )
        SectionLabel(text = "Stream", modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(PanelLow)) {
            modelName?.let { DetailRow("Camera", it) }
            DetailRow(
                label = "Size",
                value = active?.let { "${it.format.label} ${it.label}" } ?: "...",
                onClick = if (options.size > 1) ({ pickerOpen = !pickerOpen }) else null,
            )
            if (wireFormats.isNotEmpty()) {
                DetailRow("Sent as", wireFormats.joinToString(" and ") { it.label })
            }
            DetailRow("Frame rate", stats?.let { "%.1f fps".format(it.fps) } ?: "...")
            DetailRow("First frame", stats?.firstFrameMs?.let { "%.1f s".format(it / 1000f) } ?: "...")
            DetailRow("Longest gap", stats?.takeIf { it.frames > 1 }?.let { "${it.longestGapMs} ms" } ?: "...", last = true)
        }
        AnimatedVisibility(visible = pickerOpen) {
            Column {
                SectionLabel(text = "Sizes the camera offers", modifier = Modifier.padding(start = 4.dp, top = 22.dp, bottom = 8.dp))
                Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(PanelLow)) {
                    options.forEachIndexed { index, option ->
                        OptionRow(
                            option = option,
                            selected = option == active,
                            last = index == options.lastIndex,
                            onClick = {
                                pickerOpen = false
                                onChoose(option)
                            },
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String, onClick: (() -> Unit)? = null, last: Boolean = false) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClickLabel = "Change size", onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, fontFamily = SansFamily, fontSize = 14.sp, color = TextMuted, modifier = Modifier.weight(1f))
            Text(value, fontFamily = MonoFamily, fontSize = 13.sp, color = TextPrimary)
            if (onClick != null) {
                Icon(IconChevronRight, contentDescription = null, tint = Gold, modifier = Modifier.padding(start = 8.dp).size(14.dp))
            }
        }
        if (!last) RowDivider()
    }
}

@Composable
private fun OptionRow(option: UvcStreamOption, selected: Boolean, last: Boolean, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = option.sizeLabel,
                fontFamily = SansFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 14.sp,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Text("${option.fps} fps ${option.format.label}", fontFamily = MonoFamily, fontSize = 12.sp, color = TextDim)
            Box(modifier = Modifier.padding(start = 10.dp).size(16.dp), contentAlignment = Alignment.Center) {
                if (selected) Icon(IconCheck, contentDescription = "In use", tint = Gold, modifier = Modifier.size(16.dp))
            }
        }
        if (!last) RowDivider()
    }
}

@Composable
private fun RowDivider() {
    Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
}

