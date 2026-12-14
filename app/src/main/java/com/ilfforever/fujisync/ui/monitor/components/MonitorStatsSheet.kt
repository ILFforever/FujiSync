package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.ilfforever.fujisync.ui.monitor.MonitorSource
import com.ilfforever.fujisync.ui.monitor.MonitorUiState
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.ControlBg
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * What is streaming and how it is doing, as label and value rows built by the caller. The
 * timing rows are there so a phone test can be checked against the Mac numbers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonitorStatsSheet(
    rows: List<Pair<String, String?>>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = PanelLow) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 20.dp)) {
            Text(
                text = "Stream details",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Text(
                text = "For framing only. The picture runs a little behind the camera.",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 14.dp),
            )
            Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ControlBg)) {
                rows.forEachIndexed { index, (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                        Text(value ?: "Waiting", fontFamily = SansFamily, fontSize = 14.sp, color = if (value != null) TextMuted else TextDim)
                    }
                    if (index != rows.lastIndex) {
                        Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
                    }
                }
            }
        }
    }
}

/** The rows for [MonitorStatsSheet], for either picture source. */
internal fun streamDetailRows(state: MonitorUiState): List<Pair<String, String?>> {
    val stats = state.stats
    val running = stats?.takeIf { it.frames > 1 }
    return buildList {
        state.modelName?.let { add("Camera" to it) }
        if (state.source == MonitorSource.Tether) {
            add("Connection" to "USB tether")
            add("Control" to if (state.tookControl) "FujiSync until you close Monitor" else "Camera")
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
