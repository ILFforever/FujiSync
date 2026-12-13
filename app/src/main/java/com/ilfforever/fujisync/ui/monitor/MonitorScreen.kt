package com.ilfforever.fujisync.ui.monitor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.ilfforever.fujisync.data.uvc.FeedHealth
import com.ilfforever.fujisync.ui.monitor.components.MonitorControls
import com.ilfforever.fujisync.ui.monitor.components.MonitorSetupGuide
import com.ilfforever.fujisync.ui.monitor.components.MonitorTitle
import com.ilfforever.fujisync.ui.monitor.components.MonitorTopBar
import com.ilfforever.fujisync.ui.monitor.components.MonitorViewport
import com.ilfforever.fujisync.ui.monitor.components.monitorNotice
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * The Monitor page. With a picture: in portrait the picture sits in the middle with two
 * setting rows under it; in landscape the picture fills the height. Without one: the setup guide.
 */
@Composable
fun MonitorScreen(
    viewModel: MonitorViewModel,
    onClose: () -> Unit,
    onRequestCameraPermission: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val stage = state.stage
    val hasPicture = stage == MonitorStage.Streaming || stage == MonitorStage.Opening
    val health = state.stats?.health
    val (status, statusColor) = statusFor(stage, health)

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(if (hasPicture) Color.Black else Bg)) {
        val landscape = maxWidth > maxHeight
        if (!hasPicture) {
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                MonitorTopBar(status = status, statusColor = statusColor, onClose = onClose)
                MonitorTitle()
                MonitorSetupGuide(
                    notice = monitorNotice(stage),
                    onAction = {
                        if (stage == MonitorStage.NeedsCameraPermission) onRequestCameraPermission() else viewModel.retry()
                    },
                )
            }
            return@BoxWithConstraints
        }

        val aspect = state.active?.let { it.width.toFloat() / it.height } ?: (16f / 9f)
        val viewport = @Composable { modifier: Modifier ->
            MonitorViewport(
                aspectRatio = aspect,
                health = health,
                opening = stage == MonitorStage.Opening,
                onSurfaceReady = viewModel::onSurfaceReady,
                onSurfaceGone = viewModel::onSurfaceGone,
                onRestart = viewModel::restartFeed,
                modifier = modifier,
            )
        }
        if (landscape) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                viewport(Modifier.fillMaxHeight())
                MonitorTopBar(
                    status = status,
                    statusColor = statusColor,
                    onClose = onClose,
                    modifier = Modifier.align(Alignment.TopStart).statusBarsPadding(),
                )
            }
        } else {
            // Portrait reads like a viewfinder: the picture holds the middle, settings sit in
            // two rows at the bottom and open as sheets.
            Column(modifier = Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
                MonitorTopBar(status = status, statusColor = statusColor, onClose = onClose)
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        viewport(Modifier.fillMaxWidth())
                        Text(
                            text = "For framing only. The picture runs a little behind the camera.",
                            fontFamily = SansFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = TextDim,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                        )
                    }
                }
                MonitorControls(
                    modelName = state.modelName,
                    active = state.active,
                    options = state.options,
                    wireFormats = state.wireFormats,
                    stats = state.stats,
                    onChoose = viewModel::choose,
                    onRawTest = viewModel::runRawTest,
                )
            }
        }
    }
}

@Composable
private fun statusFor(stage: MonitorStage, health: FeedHealth?): Pair<String, Color> = when {
    stage == MonitorStage.Opening -> "OPENING" to TextMuted
    stage != MonitorStage.Streaming -> "NO PICTURE" to TextMuted
    health == FeedHealth.Live -> "LIVE" to Gold
    health == FeedHealth.Stalled -> "WAITING" to TextMuted
    health == FeedHealth.Lost || health == FeedHealth.NoFirstFrame -> "NO FRAMES" to TextMuted
    else -> "STARTING" to TextMuted
}
