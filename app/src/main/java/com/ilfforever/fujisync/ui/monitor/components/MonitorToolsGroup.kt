package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.monitor.ExposureAid
import com.ilfforever.fujisync.data.monitor.FrameGuide
import com.ilfforever.fujisync.data.monitor.MonitorTools
import com.ilfforever.fujisync.data.monitor.PeakingColor
import com.ilfforever.fujisync.data.monitor.PeakingLevel
import com.ilfforever.fujisync.data.monitor.Scope
import com.ilfforever.fujisync.ui.components.IconPlus
import com.ilfforever.fujisync.ui.theme.Danger

/** What the Tools group can change. Kept as one object so the screen passes it through in one go. */
internal class MonitorToolsActions(
    val onChange: ((MonitorTools) -> MonitorTools) -> Unit,
    val onPickLut: (String?) -> Unit,
    val onImportLut: () -> Unit,
    val onRemoveLut: (String) -> Unit,
)

/**
 * The Tools group of the Monitor settings. Frame guides work on either picture. The rest read
 * the picture's pixels, so they need tether live view; in webcam mode the group says so instead.
 */
@Composable
internal fun MonitorToolsGroup(
    tools: MonitorTools,
    luts: List<String>,
    lutMessage: String?,
    pixelToolsAvailable: Boolean,
    actions: MonitorToolsActions,
) {
    val change = actions.onChange
    SettingsNote("Drawn on the phone over the picture. Nothing is sent to the camera.")

    SettingsSection("Framing") {
        ToolChoiceRow("Guide", FrameGuide.entries, tools.guide, { it.label }) { g -> change { it.copy(guide = g) } }
        ToolDivider()
        ToolSwitchRow("Thirds grid", tools.thirds) { change { it.copy(thirds = !it.thirds) } }
    }

    if (!pixelToolsAvailable) {
        SettingsNote("Exposure aids, scopes, focus peaking and LUTs need the camera in USB tether mode.")
    } else {
        SettingsSection("Exposure") {
            ToolChoiceRow("Aid", ExposureAid.entries, tools.exposure, { it.label }) { a -> change { it.copy(exposure = a) } }
            if (tools.exposure == ExposureAid.Zebra) {
                ToolDivider()
                ToolChoiceRow("Zebra from", MonitorTools.ZEBRA_LEVELS, tools.zebraLevel, { "$it%" }) { l -> change { it.copy(zebraLevel = l) } }
            }
            ToolDivider()
            ToolChoiceRow("Scope", Scope.entries, tools.scope, { it.label }) { s -> change { it.copy(scope = s) } }
        }
        if (tools.exposure == ExposureAid.FalseColor) FalseColorKey(modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp))

        SettingsSection("Focus") {
            ToolSwitchRow("Focus peaking", tools.peaking) { change { it.copy(peaking = !it.peaking) } }
            if (tools.peaking) {
                ToolDivider()
                ToolChoiceRow("Color", PeakingColor.entries, tools.peakingColor, { it.label }) { c -> change { it.copy(peakingColor = c) } }
                ToolDivider()
                ToolChoiceRow("Sensitivity", PeakingLevel.entries, tools.peakingLevel, { it.label }) { l -> change { it.copy(peakingLevel = l) } }
            }
        }

        SettingsSection("LUT preview") {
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
        if (lutMessage != null) SettingsNote(lutMessage, color = Danger)
        SettingsNote("Aids and scopes measure the picture as shown, with the LUT applied.")
    }
}
