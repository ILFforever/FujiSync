package com.ilfforever.fujisync.ui.shots

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.shots.components.LatestShotPanel
import com.ilfforever.fujisync.ui.shots.components.ShotRow
import com.ilfforever.fujisync.ui.shots.components.ShotsHeader
import com.ilfforever.fujisync.ui.shots.components.ShotsSetupGuide
import com.ilfforever.fujisync.ui.shots.components.shotsNotice
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * Tether shots. Before a camera in tether mode is connected it shows the setup guide. Once it
 * is, the newest shot fills the top and every shot from this visit is listed under it, newest
 * first. Shots stay listed if the cable comes out, with the header saying so.
 */
@Composable
fun ShotsScreen(
    viewModel: ShotsViewModel,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val latest by viewModel.latest.collectAsState()
    val thumbnails by viewModel.thumbnails.collectAsState()
    val watching = state.stage == ShotsStage.Watching
    val (status, statusColor) = statusFor(state)

    Column(modifier = Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
        ShotsHeader(status = status, statusColor = statusColor, onClose = onClose)

        if (!watching && state.shots.isEmpty()) {
            ShotsSetupGuide(notice = shotsNotice(state.stage), onAction = viewModel::retry)
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
        ) {
            Spacer(Modifier.height(10.dp))
            if (!watching) {
                Text(
                    text = "${state.modelName ?: "The camera"} is not connected. Tap here to look for it again.",
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextMuted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClickLabel = "Look for the camera again", onClick = viewModel::retry)
                        .padding(start = 4.dp, end = 4.dp, bottom = 12.dp),
                )
            }
            val shown = state.shots.firstOrNull { it.handle == latest?.handle } ?: state.shots.firstOrNull()
            LatestShotPanel(
                shot = shown,
                picture = latest?.takeIf { it.handle == shown?.handle },
                watching = watching,
            )
            if (state.shots.isNotEmpty()) {
                SectionLabel(
                    text = if (state.shots.size == 1) "1 shot so far" else "${state.shots.size} shots so far",
                    modifier = Modifier.padding(start = 4.dp, top = 26.dp, bottom = 8.dp),
                )
                Column(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(PanelLow)) {
                    state.shots.forEachIndexed { index, shot ->
                        ShotRow(
                            shot = shot,
                            thumbnail = thumbnails[shot.handle],
                            showDivider = index != state.shots.lastIndex,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun statusFor(state: ShotsUiState): Pair<String, Color> = when (state.stage) {
    ShotsStage.Watching -> (if (state.receiving) "Receiving" else "Watching") to Gold
    ShotsStage.Opening -> "Opening" to TextMuted
    else -> "Not connected" to TextMuted
}
