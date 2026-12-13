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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.uvc.FeedHealth
import com.ilfforever.fujisync.ui.monitor.components.MonitorDetails
import com.ilfforever.fujisync.ui.monitor.components.MonitorSetupGuide
import com.ilfforever.fujisync.ui.monitor.components.MonitorTitle
import com.ilfforever.fujisync.ui.monitor.components.MonitorTopBar
import com.ilfforever.fujisync.ui.monitor.components.MonitorViewport
import com.ilfforever.fujisync.ui.monitor.components.monitorNotice
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * The Monitor page. With a picture: the picture on top and stream details under it in
 * portrait, the picture alone in landscape. Without one: the setup guide.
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
            Column(modifier = Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
                MonitorTopBar(status = status, statusColor = statusColor, onClose = onClose)
                MonitorTitle()
                viewport(Modifier.fillMaxWidth().padding(top = 14.dp))
                MonitorDetails(
                    modelName = state.modelName,
                    active = state.active,
                    options = state.options,
                    wireFormats = state.wireFormats,
                    stats = state.stats,
                    onChoose = viewModel::choose,
                    onRawTest = viewModel::runRawTest,
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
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
