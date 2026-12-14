package com.ilfforever.fujisync.ui.monitor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.ilfforever.fujisync.data.uvc.FeedHealth
import com.ilfforever.fujisync.ui.monitor.components.MonitorControls
import com.ilfforever.fujisync.ui.monitor.components.MonitorReadouts
import com.ilfforever.fujisync.ui.monitor.components.MonitorSetupGuide
import com.ilfforever.fujisync.ui.monitor.components.MonitorTitle
import com.ilfforever.fujisync.ui.monitor.components.MonitorTopBar
import com.ilfforever.fujisync.ui.monitor.components.MonitorViewport
import com.ilfforever.fujisync.ui.monitor.components.TetherPicture
import com.ilfforever.fujisync.ui.monitor.components.UvcPicture
import com.ilfforever.fujisync.ui.monitor.components.monitorNotice
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * The Monitor page. With a picture: in portrait the picture sits in the middle with the
 * readouts and rows under it; in landscape the picture fills the height. Without one: the
 * setup guide. The picture comes from tether live view, or from webcam mode as the fallback.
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

        val tether = state.source == MonitorSource.Tether
        val viewport = @Composable { modifier: Modifier ->
            MonitorViewport(
                aspectRatio = state.aspectRatio,
                health = health,
                opening = stage == MonitorStage.Opening,
                startingHint = if (tether) {
                    "Waiting for the camera's first live view frame."
                } else {
                    "The camera takes about 2 seconds to send its first frame."
                },
                onRestart = viewModel::restartFeed,
                modifier = modifier,
            ) {
                if (tether) {
                    TetherPicture(frames = viewModel.tetherFrame)
                } else {
                    UvcPicture(onSurfaceReady = viewModel::onSurfaceReady, onSurfaceGone = viewModel::onSurfaceGone)
                }
            }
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
                if (tether) {
                    // Sideways, the readouts sit over the bottom of the picture on a dark band.
                    MonitorReadouts(
                        readouts = state.readouts,
                        labelColor = Color.White.copy(alpha = 0.6f),
                        valueColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                    )
                }
            }
        } else {
            // Portrait reads like a viewfinder: the picture holds the middle, readouts and rows
            // sit at the bottom and the rows open as sheets.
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
                    state = state,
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
