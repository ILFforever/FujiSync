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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.uvc.UvcFrameFormat
import com.ilfforever.fujisync.data.uvc.UvcStreamOption
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.ControlBg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** The sizes the camera offers, grouped by size (1080p, 4K...), with a gold check on the one in use. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonitorSizeSheet(
    options: List<UvcStreamOption>,
    active: UvcStreamOption?,
    onChoose: (UvcStreamOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = PanelLow) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
        ) {
            Text(
                text = "Picture size",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Text(
                text = "Sizes the camera offers. 1080p is the safe choice over USB.",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 10.dp),
            )
            options.groupBy { groupName(it) }.forEach { (name, group) ->
                SectionLabel(text = name, modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 8.dp))
                Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ControlBg)) {
                    group.forEachIndexed { index, option ->
                        SizeRow(
                            option = option,
                            selected = option == active,
                            last = index == group.lastIndex,
                            onClick = { onChoose(option) },
                        )
                    }
                }
            }
        }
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
