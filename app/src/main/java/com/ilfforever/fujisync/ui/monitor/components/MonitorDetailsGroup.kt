package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.runtime.Composable
import com.ilfforever.fujisync.ui.monitor.MonitorSource
import com.ilfforever.fujisync.ui.monitor.MonitorUiState

/**
 * The Details group of the Monitor settings: what is streaming and how it is doing. The timing
 * rows are there so a phone test can be checked against the Mac numbers. In webcam mode it also
 * offers the raw USB test, a diagnostic for a stream that opens but shows nothing.
 */
@Composable
internal fun MonitorDetailsGroup(state: MonitorUiState, onRawTest: () -> Unit) {
    SettingsNote("For framing only. The picture runs a little behind the camera.")
    val rows = streamDetailRows(state)
    SettingsSection("Stream") {
        rows.forEachIndexed { index, (label, value) ->
            SettingsInfoRow(label = label, value = value)
            if (index != rows.lastIndex) ToolDivider()
        }
    }
    if (state.source != MonitorSource.Tether) {
        SettingsSection("Diagnostics") {
            SettingsInfoRow(label = "Raw USB test", value = null, action = "Run", onAction = onRawTest)
        }
    }
}

/** The rows for the Details group, for either picture source. */
internal fun streamDetailRows(state: MonitorUiState): List<Pair<String, String?>> {
    val stats = state.stats
    val running = stats?.takeIf { it.frames > 1 }
    return buildList {
        state.modelName?.let { add("Camera" to it) }
        if (state.source == MonitorSource.Tether) {
            add("Connection" to "USB tether")
            add("Frame size" to state.frameSize?.let { (w, h) -> "$w × $h" })
        } else {
            add("Connection" to "USB webcam")
            add("Picture size" to state.active?.label)
            if (state.wireFormats.isNotEmpty()) add("Sent as" to state.wireFormats.joinToString(" and ") { it.label })
        }
        add("Frame rate" to running?.let { "%.1f fps".format(it.fps) })
        add("First frame" to stats?.firstFrameMs?.let { "%.1f s".format(it / 1000f) })
        add("Longest gap" to running?.let { "${it.longestGapMs} ms" })
    }
}
