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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.uvc.FeedHealth
import com.ilfforever.fujisync.ui.monitor.components.MonitorControls
import com.ilfforever.fujisync.ui.monitor.components.MonitorExposureSheet
import com.ilfforever.fujisync.ui.monitor.components.MonitorReadouts
import com.ilfforever.fujisync.ui.monitor.components.MonitorSetupGuide
import com.ilfforever.fujisync.ui.monitor.components.MonitorExposureSheet
import com.ilfforever.fujisync.ui.monitor.components.MonitorShutterBar
import com.ilfforever.fujisync.ui.monitor.components.MonitorTitle
import com.ilfforever.fujisync.ui.monitor.components.MonitorTopBar
import com.ilfforever.fujisync.ui.monitor.components.MonitorViewport
import com.ilfforever.fujisync.ui.monitor.components.MonitorToolsActions
import com.ilfforever.fujisync.ui.monitor.components.MonitorToolsSheet
import com.ilfforever.fujisync.ui.monitor.components.TetherPictureLayer
import com.ilfforever.fujisync.ui.monitor.components.UvcPictureLayer
import com.ilfforever.fujisync.ui.monitor.components.toolsSummary
import com.ilfforever.fujisync.data.monitor.MonitorTools
import com.ilfforever.fujisync.ui.monitor.components.RecordingBadge
import com.ilfforever.fujisync.ui.monitor.components.UvcPicture
import com.ilfforever.fujisync.ui.monitor.components.monitorNotice
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import kotlinx.coroutines.delay

/**
 * The Monitor page. With a picture: in portrait the picture sits in the middle with shutter/AF,
 * tappable readouts and rows under it; in landscape the picture fills the height. Without one:
 * the setup guide. The picture comes from tether live view, or from webcam mode as the fallback.
 */
@Composable
fun MonitorScreen(
    viewModel: MonitorViewModel,
    onClose: () -> Unit,
    onRequestCameraPermission: () -> Unit,
    onImportLut: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val tools by viewModel.tools.tools.collectAsState()
    var toolsOpen by rememberSaveable { mutableStateOf(false) }
    val stage = state.stage
    val hasPicture = stage == MonitorStage.Streaming || stage == MonitorStage.Opening
    val health = state.stats?.health
    val (status, statusColor) = statusFor(stage, health)

    LaunchedEffect(state.actionStatus) {
        if (state.actionStatus != null) {
            delay(2_500L)
            viewModel.clearActionStatus()
        }
    }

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
        if (toolsOpen) {
            MonitorToolsPanel(viewModel = viewModel, tools = tools, tether = tether, onImportLut = onImportLut) { toolsOpen = false }
        }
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
                    TetherPictureLayer(
                        frames = viewModel.tetherFrame,
                        processed = viewModel.tools.processed,
                        tools = tools,
                        onTapToFocus = viewModel::tapToFocus,
                    )
                } else {
                    UvcPictureLayer(tools = tools) {
                        UvcPicture(onSurfaceReady = viewModel::onSurfaceReady, onSurfaceGone = viewModel::onSurfaceGone)
                    }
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
                    onTools = { toolsOpen = true },
                )
                if (tether && state.readouts.isRecording && state.readouts.recordingElapsed != null) {
                    RecordingBadge(
                        elapsed = state.readouts.recordingElapsed!!,
                        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp),
                    )
                }
                if (tether) {
                    MonitorShutterBar(
                        movieMode = state.readouts.movieMode,
                        isRecording = state.readouts.isRecording,
                        recordingElapsed = state.readouts.recordingElapsed,
                        onShutter = viewModel::triggerShutter,
                        onToggleRecord = viewModel::toggleMovieRecord,
                        onAf = viewModel::triggerAf,
                        vertical = true,
                        onDark = true,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .navigationBarsPadding()
                            .padding(end = 20.dp),
                    )
                    // Sideways, the readouts sit over the bottom of the picture on a dark band.
                    MonitorReadouts(
                        readouts = state.readouts,
                        onControlClick = viewModel::openExposurePicker,
                        labelColor = Color.White.copy(alpha = 0.6f),
                        valueColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                    )
                }
                state.actionStatus?.let { msg ->
                    ActionStatusPill(
                        message = msg,
                        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 48.dp),
                    )
                }
            }
        } else {
            // Portrait reads like a viewfinder: the picture holds the middle, shutter/AF, readouts
            // and rows sit at the bottom and the rows open as sheets.
            Column(modifier = Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
                MonitorTopBar(status = status, statusColor = statusColor, onClose = onClose)
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        viewport(Modifier.fillMaxWidth())
                        Text(
                            text = if (tether) {
                                "Tap picture to focus. Tap Shutter, Aperture, or ISO to adjust."
                            } else {
                                "For framing only. The picture runs a little behind the camera."
                            },
                            fontFamily = SansFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = TextDim,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                        )
                    }
                    state.actionStatus?.let { msg ->
                        ActionStatusPill(
                            message = msg,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                        )
                    }
                }
                MonitorControls(
                    state = state,
                    toolsSummary = toolsSummary(tools, pixelToolsAvailable = tether),
                    onOpenTools = { toolsOpen = true },
                    onChoose = viewModel::choose,
                    onRawTest = viewModel::runRawTest,
                    onShutter = viewModel::triggerShutter,
                    onToggleRecord = viewModel::toggleMovieRecord,
                    onAf = viewModel::triggerAf,
                    onExposureClick = viewModel::openExposurePicker,
                    onSelectLiveViewSize = viewModel::setLiveViewSize,
                    onSelectLiveViewQuality = viewModel::setLiveViewQuality,
                )
            }
        }
    }

    state.exposurePicker?.let { picker ->
        MonitorExposureSheet(
            picker = picker,
            onSelect = viewModel::selectExposureOption,
            onDismiss = viewModel::dismissExposurePicker,
        )
    }
}

@Composable
private fun ActionStatusPill(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        fontFamily = SansFamily,
        fontSize = 12.sp,
        color = Color.White,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

/** The tools sheet, fed from the view model's tools holder. */
@Composable
private fun MonitorToolsPanel(
    viewModel: MonitorViewModel,
    tools: MonitorTools,
    tether: Boolean,
    onImportLut: () -> Unit,
    onDismiss: () -> Unit,
) {
    val holder = viewModel.tools
    val luts by holder.luts.collectAsState()
    val lutMessage by holder.lutMessage.collectAsState()
    MonitorToolsSheet(
        tools = tools,
        luts = luts,
        lutMessage = lutMessage,
        pixelToolsAvailable = tether,
        actions = remember(holder, onImportLut) {
            MonitorToolsActions(
                onChange = holder::update,
                onPickLut = holder::chooseLut,
                onImportLut = onImportLut,
                onRemoveLut = holder::removeLut,
            )
        },
        onDismiss = {
            holder.dismissLutMessage()
            onDismiss()
        },
    )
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
