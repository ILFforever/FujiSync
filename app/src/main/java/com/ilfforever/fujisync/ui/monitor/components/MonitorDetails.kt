package com.ilfforever.fujisync.ui.monitor.components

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.uvc.FeedStats
import com.ilfforever.fujisync.data.uvc.UvcDescriptorFormat
import com.ilfforever.fujisync.data.uvc.UvcStreamOption
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Under the picture in portrait: what is streaming and how it is doing. The timing rows are
 * there so a phone test can be checked against the Mac numbers. Picture size opens the sheet.
 */
@Composable
internal fun MonitorDetails(
    modelName: String?,
    active: UvcStreamOption?,
    options: List<UvcStreamOption>,
    wireFormats: List<UvcDescriptorFormat>,
    stats: FeedStats?,
    onChoose: (UvcStreamOption) -> Unit,
    onRawTest: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Text(
            text = "For framing only. The picture runs a little behind the camera.",
            fontFamily = SansFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 22.dp),
        )
        SectionLabel(text = "Stream", modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Column(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(PanelLow)) {
            modelName?.let { DetailRow("Camera", it) }
            DetailRow(
                label = "Picture size",
                value = active?.label,
                onClick = if (options.size > 1) ({ sheetOpen = true }) else null,
            )
            if (wireFormats.isNotEmpty()) DetailRow("Sent as", wireFormats.joinToString(" and ") { it.label })
            DetailRow("Frame rate", stats?.takeIf { it.frames > 1 }?.let { "%.1f fps".format(it.fps) })
            DetailRow("First frame", stats?.firstFrameMs?.let { "%.1f s".format(it / 1000f) })
            DetailRow("Longest gap", stats?.takeIf { it.frames > 1 }?.let { "${it.longestGapMs} ms" })
            DetailRow("Raw USB test", "Tap to run", onClick = onRawTest, last = true)
        }
        Spacer(Modifier.height(24.dp))
    }
    if (sheetOpen) {
        MonitorSizeSheet(
            options = options,
            active = active,
            onChoose = {
                sheetOpen = false
                onChoose(it)
            },
            onDismiss = { sheetOpen = false },
        )
    }
}

/** Label left, value right, like the Profile rows. A value not known yet reads "Waiting". */
@Composable
private fun DetailRow(label: String, value: String?, onClick: (() -> Unit)? = null, last: Boolean = false) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .then(if (onClick != null) Modifier.clickable(onClickLabel = "Change picture size", onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
            Text(value ?: "Waiting", fontFamily = SansFamily, fontSize = 14.sp, color = if (value != null) TextMuted else TextDim)
            if (onClick != null) {
                Icon(IconChevronRight, contentDescription = null, tint = TextDim, modifier = Modifier.padding(start = 8.dp).size(14.dp))
            }
        }
        if (!last) Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
    }
}
