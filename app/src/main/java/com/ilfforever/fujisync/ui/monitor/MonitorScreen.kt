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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.monitor.components.ActionStatusNote
import com.ilfforever.fujisync.ui.monitor.components.LastShotButton
import com.ilfforever.fujisync.ui.monitor.components.MonitorControls
import com.ilfforever.fujisync.ui.monitor.components.MonitorExposureScale
import com.ilfforever.fujisync.ui.monitor.components.MonitorReadouts
import com.ilfforever.fujisync.ui.monitor.components.MonitorSettingsGroup
import com.ilfforever.fujisync.ui.monitor.components.MonitorSetupGuide
import com.ilfforever.fujisync.ui.monitor.components.MonitorShutterBar
import com.ilfforever.fujisync.ui.monitor.components.MonitorTitle
import com.ilfforever.fujisync.ui.monitor.components.MonitorTopBar
import com.ilfforever.fujisync.ui.monitor.components.MonitorViewport
import com.ilfforever.fujisync.ui.monitor.components.RecordingBadge
import com.ilfforever.fujisync.ui.monitor.components.ShootingBadge
import com.ilfforever.fujisync.ui.monitor.components.TetherPictureLayer
import com.ilfforever.fujisync.ui.monitor.components.UvcPicture
import com.ilfforever.fujisync.ui.monitor.components.UvcPictureLayer
import com.ilfforever.fujisync.ui.monitor.components.monitorNotice
import com.ilfforever.fujisync.ui.monitor.components.statusFor
import com.ilfforever.fujisync.ui.monitor.components.toolsSummary
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import kotlinx.coroutines.delay

/**
 * The Monitor page: live view, the shutter, and the shots copied to the phone, on one page.
 * Upright the picture holds the middle with the shutter, readouts and rows under it; sideways
 * the picture fills the height with the shutter on the right. Settings and the session's shots
 * open over the picture, as a sheet upright and a side panel sideways. Without a picture: the
 * setup guide. The picture comes from tether live view, or from webcam mode as the fallback.
 */
@Composable
fun MonitorScreen(
    viewModel: MonitorViewModel,
    onClose: () -> Unit,
    onRequestCameraPermission: () -> Unit,
    onImportLut: () -> Unit,
    onRotate: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val tools by viewModel.tools.tools.collectAsState()
    val prefs by viewModel.prefs.collectAsState()
    val copied by viewModel.shots.collectAsState()
    val thumbnails by viewModel.shotThumbnails.collectAsState()
    val punchIn by viewModel.tools.punchIn.collectAsState()
    val reference by viewModel.tools.reference.collectAsState()
    val interval by viewModel.shooting.intervalState.collectAsState()
    val recording by viewModel.shooting.recording.collectAsState()
    var settingsOpen by rememberSaveable { mutableStateOf<MonitorSettingsGroup?>(null) }
    var shotsOpen by rememberSaveable { mutableStateOf(false) }
    val stage = state.stage
    val hasPicture = stage == MonitorStage.Streaming || stage == MonitorStage.Opening
    val (status, statusColor) = statusFor(stage, state.stats?.health)
    val tether = state.source == MonitorSource.Tether
    val readouts = state.readouts

    KeepScreenOn(prefs.keepScreenOn && hasPicture)
    LaunchedEffect(state.actionStatus) {
        if (state.actionStatus != null) {
            delay(2_500L)
            viewModel.clearActionStatus()
        }
    }

    // In stills mode the newest shot sits beside the shutter; movie mode keeps the space clear.
    val newest = copied.shots.firstOrNull()?.takeIf { tether && !readouts.movieMode }
    val openShots = { shotsOpen = true }
    val lastShotUpright: (@Composable () -> Unit)? = if (newest == null) null else {
        { LastShotButton(shot = newest, thumbnail = thumbnails[newest.handle], onClick = openShots) }
    }
    val lastShotSideways: (@Composable () -> Unit)? = if (newest == null) null else {
        { LastShotButton(shot = newest, thumbnail = thumbnails[newest.handle], onDark = true, onClick = openShots) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(if (hasPicture) Color.Black else Bg)) {
        val sideways = maxWidth > maxHeight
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

        val zoom: (() -> Unit)? = if (tether) viewModel.tools::cyclePunchIn else null
        val zoomLabel = punchIn.takeIf { it.on }?.label
        val badge = @Composable { modifier: Modifier ->
            ShootingBadge(
                interval = interval,
                recording = recording,
                onStopInterval = viewModel.shooting.interval::stop,
                onStopRecording = viewModel.shooting::stopRecording,
                modifier = modifier,
            )
        }
        val viewport = @Composable { modifier: Modifier ->
            MonitorViewport(
                // A desqueeze widens the picture's shape; the picture fills it.
                aspectRatio = state.aspectRatio * tools.desqueeze.factor,
                health = state.stats?.health,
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
                        punchIn = punchIn,
                        onPan = viewModel.tools::panPunchIn,
                        onTapToFocus = viewModel::tapToFocus,
                        reference = reference,
                        recording = readouts.isRecording,
                    )
                } else {
                    UvcPictureLayer(tools = tools) {
                        UvcPicture(onSurfaceReady = viewModel::onSurfaceReady, onSurfaceGone = viewModel::onSurfaceGone)
                    }
                }
            }
        }

        if (sideways) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                viewport(Modifier.fillMaxHeight())
                MonitorTopBar(
                    status = status,
                    statusColor = statusColor,
                    onClose = onClose,
                    modifier = Modifier.align(Alignment.TopStart).statusBarsPadding(),
                    onSettings = { settingsOpen = MonitorSettingsGroup.Tools },
                    onRotate = onRotate,
                    onZoom = zoom,
                    zoomLabel = zoomLabel,
                )
                badge(Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 40.dp))
                if (tether && readouts.isRecording && readouts.recordingElapsed != null) {
                    RecordingBadge(
                        elapsed = readouts.recordingElapsed,
                        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 16.dp),
                    )
                }
                if (tether) {
                    MonitorShutterBar(
                        movieMode = readouts.movieMode,
                        isRecording = readouts.isRecording,
                        recordingElapsed = readouts.recordingElapsed,
                        onShutter = viewModel::triggerShutter,
                        onToggleRecord = viewModel::toggleMovieRecord,
                        onAf = viewModel::triggerAf,
                        vertical = true,
                        onDark = true,
                        trailing = lastShotSideways,
                        modifier = Modifier.align(Alignment.CenterEnd).navigationBarsPadding().padding(end = 20.dp),
                    )
                    // Sideways, the readouts sit over the bottom of the picture on a dark band.
                    MonitorReadouts(
                        readouts = readouts,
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
                    ActionStatusNote(message = msg, modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 48.dp))
                }
            }
        } else {
            // Upright reads like a viewfinder: the picture holds the middle, shutter/AF, readouts
            // and rows sit at the bottom and the rows open the settings over the picture.
            Column(modifier = Modifier.fillMaxSize().background(Bg).statusBarsPadding()) {
                MonitorTopBar(
                    status = status,
                    statusColor = statusColor,
                    onClose = onClose,
                    onRotate = onRotate,
                    onZoom = zoom,
                    zoomLabel = zoomLabel,
                )
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        viewport(Modifier.fillMaxWidth())
                        Text(
                            text = if (tether) {
                                if (punchIn.on) "Drag to move around. Tap to focus." else "Tap the picture to focus. Tap a setting to change it."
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
                        ActionStatusNote(message = msg, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp))
                    }
                    badge(Modifier.align(Alignment.TopCenter).padding(top = 8.dp))
                }
                MonitorControls(
                    state = state,
                    toolsSummary = toolsSummary(tools, pixelToolsAvailable = tether),
                    copyingSummary = copyingSummary(readouts.movieMode, prefs.copyShots, prefs.copyClips),
                    shootingSummary = when {
                        recording.active -> "Recording to phone"
                        interval.running -> "Interval running"
                        else -> "Off"
                    },
                    onOpenSettings = { settingsOpen = it },
                    onShutter = viewModel::triggerShutter,
                    onToggleRecord = viewModel::toggleMovieRecord,
                    onAf = viewModel::triggerAf,
                    onExposureClick = viewModel::openExposurePicker,
                    lastShot = lastShotUpright,
                )
            }
        }

        settingsOpen?.let { group ->
            MonitorSettingsOverlay(
                viewModel = viewModel,
                state = state,
                open = group,
                sideways = sideways,
                onOpen = { settingsOpen = it },
                onShowCopied = {
                    settingsOpen = null
                    shotsOpen = true
                },
                onImportLut = onImportLut,
                onDismiss = { settingsOpen = null },
            )
        }
        if (shotsOpen) {
            MonitorShotsOverlay(viewModel = viewModel, sideways = sideways, onDismiss = { shotsOpen = false })
        }
        state.exposurePicker?.let { picker ->
            MonitorExposureScale(
                picker = picker,
                onSelect = viewModel::selectExposureOption,
                onDismiss = viewModel::dismissExposurePicker,
            )
        }
    }
}

/** Keeps the phone's screen awake while [on], so it does not dim in the middle of a shoot. */
@Composable
private fun KeepScreenOn(on: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, on) {
        view.keepScreenOn = on
        onDispose { view.keepScreenOn = false }
    }
}
