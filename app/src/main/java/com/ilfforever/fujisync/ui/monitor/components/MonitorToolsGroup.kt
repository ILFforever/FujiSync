package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.monitor.Desqueeze
import com.ilfforever.fujisync.data.monitor.ExposureAid
import com.ilfforever.fujisync.data.monitor.FrameGuide
import com.ilfforever.fujisync.data.monitor.LogCurve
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
    val onGrabReference: () -> Unit,
    val onClearReference: () -> Unit,
)

/**
 * The Tools group of the Monitor settings. Frame guides, safe areas and desqueeze work on either
 * picture. The rest read the picture's pixels, so they need tether live view; in webcam mode the
 * group says so instead.
 */
@Composable
internal fun MonitorToolsGroup(
    tools: MonitorTools,
    luts: List<String>,
    lutMessage: String?,
    pixelToolsAvailable: Boolean,
    hasReference: Boolean,
    actions: MonitorToolsActions,
) {
    val change = actions.onChange
    SettingsNote("Drawn on the phone over the picture. Nothing is sent to the camera.")

    SettingsSection("Frame guide") {
        FrameGuide.entries.forEachIndexed { i, g ->
            if (i > 0) ToolDivider()
            ToolPickRow(label = g.label, checked = tools.guide == g, onClick = { change { it.copy(guide = g) } })
        }
    }

    SettingsSection("Framing") {
        ToolSwitchRow("Thirds grid", tools.thirds) { change { it.copy(thirds = !it.thirds) } }
        ToolDivider()
        ToolSwitchRow("Safe area", tools.safeArea) { change { it.copy(safeArea = !it.safeArea) } }
        if (pixelToolsAvailable) {
            // Only tether mode knows when the camera is recording.
            ToolDivider()
            ToolSwitchRow("Red border when recording", tools.recordBorder) { change { it.copy(recordBorder = !it.recordBorder) } }
        }
        ToolDivider()
        ToolChoiceRow("Desqueeze", Desqueeze.entries, tools.desqueeze, { it.label }) { d -> change { it.copy(desqueeze = d) } }
    }
    SettingsNote("Safe area marks 90 and 80 percent of the frame. Desqueeze stretches the picture back out for an anamorphic lens.")

    if (!pixelToolsAvailable) {
        SettingsNote("Exposure aids, scopes, focus peaking and LUTs need the camera in USB tether mode.")
    } else {
        SettingsSection("Exposure") {
            ToolChoiceRow("Aid", ExposureAid.entries, tools.exposure, { it.label }) { a -> change { it.copy(exposure = a) } }
            if (tools.exposure == ExposureAid.Zebra) {
                ToolDivider()
                ToolChoiceRow("Zebra from", MonitorTools.ZEBRA_LEVELS, tools.zebraLevel, { "$it%" }) { l -> change { it.copy(zebraLevel = l) } }
            }
            if (tools.exposure == ExposureAid.LogStops) {
                ToolDivider()
                ToolChoiceRow("Curve", LogCurve.entries, tools.logCurve, { it.label }) { c -> change { it.copy(logCurve = c) } }
            }
            ToolDivider()
            ToolChoiceRow("Scope", Scope.entries, tools.scope, { it.label }) { s -> change { it.copy(scope = s) } }
        }
        if (tools.exposure == ExposureAid.FalseColor) FalseColorKey(modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp))
        if (tools.exposure == ExposureAid.LogStops) {
            FalseColorKey(log = true, modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp))
            SettingsNote(
                "For when the camera records in ${tools.logCurve.label} and the picture here is flat. " +
                    "With F-Log View Assist on, use plain false color instead.",
            )
        }

        SettingsSection("Focus") {
            ToolSwitchRow("Focus peaking", tools.peaking) { change { it.copy(peaking = !it.peaking) } }
            if (tools.peaking) {
                ToolDivider()
                ToolChoiceRow("Color", PeakingColor.entries, tools.peakingColor, { it.label }) { c -> change { it.copy(peakingColor = c) } }
                ToolDivider()
                ToolChoiceRow("Sensitivity", PeakingLevel.entries, tools.peakingLevel, { it.label }) { l -> change { it.copy(peakingLevel = l) } }
                ToolDivider()
                ToolSwitchRow("Black and white picture", tools.peakingMono) { change { it.copy(peakingMono = !it.peakingMono) } }
            }
        }
        if (tools.peaking) {
            SettingsNote("Pick a colour the scene doesn't have. Black and white makes the marks easier to see in a busy, colourful scene.")
        }

        SettingsSection("Reference frame") {
            SettingsInfoRow(label = if (hasReference) "Save a new reference" else "Save this frame", value = null, action = "Save", onAction = actions.onGrabReference)
            if (hasReference) {
                ToolDivider()
                ToolChoiceRow("Show", MonitorTools.REFERENCE_OPACITIES, tools.referenceOpacity, { if (it == 0) "Off" else "$it%" }) { o ->
                    change { it.copy(referenceOpacity = o) }
                }
                ToolDivider()
                SettingsInfoRow(label = "Saved reference", value = null, action = "Clear", onAction = actions.onClearReference)
            }
        }
        SettingsNote("Lays a saved frame over the live picture, to line a shot up again. It stays saved until you clear it.")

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
            if (tools.lut != null) {
                ToolDivider()
                ToolChoiceRow("Scopes read", listOf(false, true), tools.scopesBeforeLut, { if (it) "Log picture" else "LUT picture" }) { b ->
                    change { it.copy(scopesBeforeLut = b) }
                }
            }
        }
        if (lutMessage != null) SettingsNote(lutMessage, color = Danger)
        SettingsNote(
            "Zebra, false color and peaking measure the picture with the LUT. Log stops always reads the " +
                "camera's picture from before the LUT. The scopes read whichever you pick above.",
        )
    }
}
