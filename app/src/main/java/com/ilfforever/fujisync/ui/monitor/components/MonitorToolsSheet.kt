package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.monitor.ExposureAid
import com.ilfforever.fujisync.data.monitor.FrameGuide
import com.ilfforever.fujisync.data.monitor.MonitorTools
import com.ilfforever.fujisync.data.monitor.PeakingColor
import com.ilfforever.fujisync.data.monitor.PeakingLevel
import com.ilfforever.fujisync.data.monitor.Scope
import com.ilfforever.fujisync.ui.components.IconPlus
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.ControlBg
import com.ilfforever.fujisync.ui.theme.Danger
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** What the sheet can change. Kept as one object so the screen passes it through in one go. */
internal class MonitorToolsActions(
    val onChange: ((MonitorTools) -> MonitorTools) -> Unit,
    val onPickLut: (String?) -> Unit,
    val onImportLut: () -> Unit,
    val onRemoveLut: (String) -> Unit,
)

/**
 * The Monitor tools. Frame guides work on either picture. The rest read the picture's pixels,
 * so they need tether live view; in webcam mode the sheet says so instead of showing them.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonitorToolsSheet(
    tools: MonitorTools,
    luts: List<String>,
    lutMessage: String?,
    pixelToolsAvailable: Boolean,
    actions: MonitorToolsActions,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val change = actions.onChange
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = PanelLow) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
        ) {
            Text(
                text = "Monitor tools",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Note("Drawn on the phone over the picture. Nothing is sent to the camera.")

            Section("Framing") {
                ToolChoiceRow("Guide", FrameGuide.entries, tools.guide, { it.label }) { g -> change { it.copy(guide = g) } }
                ToolDivider()
                ToolSwitchRow("Thirds grid", tools.thirds) { change { it.copy(thirds = !it.thirds) } }
            }

            if (!pixelToolsAvailable) {
                Note("Exposure aids, scopes, focus peaking and LUTs need the camera in USB tether mode.")
            } else {
                Section("Exposure") {
                    ToolChoiceRow("Aid", ExposureAid.entries, tools.exposure, { it.label }) { a -> change { it.copy(exposure = a) } }
                    if (tools.exposure == ExposureAid.Zebra) {
                        ToolDivider()
                        ToolChoiceRow("Zebra from", MonitorTools.ZEBRA_LEVELS, tools.zebraLevel, { "$it%" }) { l -> change { it.copy(zebraLevel = l) } }
                    }
                    ToolDivider()
                    ToolChoiceRow("Scope", Scope.entries, tools.scope, { it.label }) { s -> change { it.copy(scope = s) } }
                }
                if (tools.exposure == ExposureAid.FalseColor) FalseColorKey(modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp))

                Section("Focus") {
                    ToolSwitchRow("Focus peaking", tools.peaking) { change { it.copy(peaking = !it.peaking) } }
                    if (tools.peaking) {
                        ToolDivider()
                        ToolChoiceRow("Color", PeakingColor.entries, tools.peakingColor, { it.label }) { c -> change { it.copy(peakingColor = c) } }
                        ToolDivider()
                        ToolChoiceRow("Sensitivity", PeakingLevel.entries, tools.peakingLevel, { it.label }) { l -> change { it.copy(peakingLevel = l) } }
                    }
                }

                Section("LUT preview") {
                    ToolPickRow("None", checked = tools.lut == null, onClick = { actions.onPickLut(null) })
                    luts.forEach { name ->
                        ToolDivider()
                        val inUse = tools.lut == name
                        ToolPickRow(
                            label = name.removeSuffix(".cube"),
                            checked = inUse,
                            onClick = { actions.onPickLut(name) },
                            action = if (inUse) "Remove" else null,
                            onAction = { actions.onRemoveLut(name) },
                        )
                    }
                    ToolDivider()
                    ToolPickRow("Import a .cube file", checked = false, onClick = actions.onImportLut, icon = IconPlus)
                }
                if (lutMessage != null) Note(lutMessage, color = Danger)
                Note("Aids and scopes measure the picture as shown, with the LUT applied.")
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    SectionLabel(text = title, modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp))
    Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ControlBg), content = content)
}

@Composable
private fun Note(text: String, color: Color = TextMuted) {
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = color,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
    )
}
