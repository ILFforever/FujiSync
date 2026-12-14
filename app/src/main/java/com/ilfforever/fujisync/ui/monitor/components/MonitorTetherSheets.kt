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
import com.ilfforever.fujisync.data.tether.LiveViewQuality
import com.ilfforever.fujisync.data.tether.LiveViewSize
import com.ilfforever.fujisync.data.tether.TetherExposureControl
import com.ilfforever.fujisync.data.tether.TetherExposurePickerState
import com.ilfforever.fujisync.data.tether.TetherLiveViewSettings
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.ControlBg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** Bottom sheet listing the camera's supported stops for Shutter, Aperture, or ISO. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonitorExposureSheet(
    picker: TetherExposurePickerState,
    onSelect: (TetherExposureControl, ByteArray) -> Unit,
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
                text = picker.control.title,
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
            when {
                picker.loading -> {
                    Text(
                        text = "Reading options from camera…",
                        fontFamily = SansFamily,
                        fontSize = 14.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 14.dp),
                    )
                }
                picker.error != null || picker.options.isEmpty() -> {
                    Text(
                        text = picker.error ?: "No options available.",
                        fontFamily = SansFamily,
                        fontSize = 14.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 14.dp),
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ControlBg),
                    ) {
                        picker.options.forEachIndexed { index, option ->
                            OptionRow(
                                label = option.label,
                                selected = option.selected,
                                last = index == picker.options.lastIndex,
                                mono = true,
                                onClick = { onSelect(picker.control, option.payload) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Bottom sheet for selecting live view image size (S/M/L) and JPEG quality (Fine/Normal/Basic). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonitorLiveViewSheet(
    settings: TetherLiveViewSettings,
    onSelectSize: (LiveViewSize) -> Unit,
    onSelectQuality: (LiveViewQuality) -> Unit,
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
                text = "Live view quality",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Text(
                text = "Larger frames look sharper; smaller frames run faster over USB.",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 8.dp),
            )
            if (settings.sizeSupported) {
                SectionLabel(text = "Frame size", modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 8.dp))
                Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ControlBg)) {
                    settings.availableSizes.forEachIndexed { index, item ->
                        OptionRow(
                            label = when (item) {
                                LiveViewSize.Small -> "Small (S)"
                                LiveViewSize.Medium -> "Medium (M)"
                                LiveViewSize.Large -> "Large (L)"
                            },
                            selected = settings.size == item,
                            last = index == settings.availableSizes.lastIndex,
                            onClick = { onSelectSize(item) },
                        )
                    }
                }
            }
            if (settings.qualitySupported) {
                SectionLabel(text = "JPEG quality", modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 8.dp))
                Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ControlBg)) {
                    settings.availableQualities.forEachIndexed { index, item ->
                        OptionRow(
                            label = item.label,
                            selected = settings.quality == item,
                            last = index == settings.availableQualities.lastIndex,
                            onClick = { onSelectQuality(item) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    last: Boolean,
    mono: Boolean = false,
    onClick: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                fontFamily = if (mono) MonoFamily else SansFamily,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                fontSize = 15.sp,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                if (selected) Icon(IconCheck, contentDescription = "Selected", tint = Gold, modifier = Modifier.size(16.dp))
            }
        }
        if (!last) Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
    }
}
