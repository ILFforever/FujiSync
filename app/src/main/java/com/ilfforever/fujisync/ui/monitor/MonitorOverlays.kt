package com.ilfforever.fujisync.ui.monitor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.ilfforever.fujisync.ui.monitor.components.MonitorCopyingActions
import com.ilfforever.fujisync.ui.monitor.components.MonitorCopyingGroup
import com.ilfforever.fujisync.ui.monitor.components.MonitorDetailsGroup
import com.ilfforever.fujisync.ui.monitor.components.MonitorOverlay
import com.ilfforever.fujisync.ui.monitor.components.MonitorPictureActions
import com.ilfforever.fujisync.ui.monitor.components.MonitorPictureGroup
import com.ilfforever.fujisync.ui.monitor.components.MonitorSettingsGroup
import com.ilfforever.fujisync.ui.monitor.components.MonitorSettingsPanel
import com.ilfforever.fujisync.ui.monitor.components.MonitorShootingActions
import com.ilfforever.fujisync.ui.monitor.components.MonitorShootingGroup
import com.ilfforever.fujisync.ui.monitor.components.MonitorShotsPanel
import com.ilfforever.fujisync.ui.monitor.components.MonitorToolsActions
import com.ilfforever.fujisync.ui.monitor.components.MonitorToolsGroup

/**
 * The Monitor settings, laid over the picture and fed from the view model. Webcam mode has no
 * Shooting or Copying group, since the phone cannot work the camera there.
 */
@Composable
internal fun MonitorSettingsOverlay(
    viewModel: MonitorViewModel,
    state: MonitorUiState,
    open: MonitorSettingsGroup,
    sideways: Boolean,
    onOpen: (MonitorSettingsGroup) -> Unit,
    onShowCopied: () -> Unit,
    onImportLut: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tether = state.source == MonitorSource.Tether
    val holder = viewModel.tools
    val tools by holder.tools.collectAsState()
    val luts by holder.luts.collectAsState()
    val lutMessage by holder.lutMessage.collectAsState()
    val reference by holder.reference.collectAsState()
    val prefs by viewModel.prefs.collectAsState()
    val copied by viewModel.shots.collectAsState()
    val interval by viewModel.shooting.intervalState.collectAsState()
    val recording by viewModel.shooting.recording.collectAsState()
    val tetherOnly = setOf(MonitorSettingsGroup.Shooting, MonitorSettingsGroup.Copying)
    val groups = MonitorSettingsGroup.entries.filter { tether || it !in tetherOnly }
    val shown = open.takeIf { it in groups } ?: MonitorSettingsGroup.Tools
    val close = {
        holder.dismissLutMessage()
        viewModel.shooting.clearRecordingMessage()
        onDismiss()
    }

    MonitorOverlay(sideways = sideways, onDismiss = close) {
        MonitorSettingsPanel(groups = groups, open = shown, onOpen = onOpen, onDone = close) {
            when (shown) {
                MonitorSettingsGroup.Tools -> MonitorToolsGroup(
                    tools = tools,
                    luts = luts,
                    lutMessage = lutMessage,
                    pixelToolsAvailable = tether,
                    hasReference = reference != null,
                    actions = remember(holder, onImportLut) {
                        MonitorToolsActions(
                            onChange = holder::update,
                            onPickLut = holder::chooseLut,
                            onImportLut = onImportLut,
                            onRemoveLut = holder::removeLut,
                            onGrabReference = holder::grabReference,
                            onClearReference = holder::clearReference,
                        )
                    },
                )
                MonitorSettingsGroup.Picture -> MonitorPictureGroup(
                    tether = tether,
                    liveView = state.liveViewSettings,
                    webcamOptions = state.options,
                    webcamActive = state.active,
                    keepScreenOn = prefs.keepScreenOn,
                    actions = remember(viewModel) {
                        MonitorPictureActions(
                            onLiveViewSize = viewModel::setLiveViewSize,
                            onLiveViewQuality = viewModel::setLiveViewQuality,
                            onWebcamSize = viewModel::choose,
                            onKeepScreenOn = viewModel::setKeepScreenOn,
                        )
                    },
                )
                MonitorSettingsGroup.Shooting -> MonitorShootingGroup(
                    prefs = prefs,
                    interval = interval,
                    recording = recording,
                    movieMode = state.readouts.movieMode,
                    actions = remember(viewModel) {
                        MonitorShootingActions(
                            onPrefs = viewModel::updatePrefs,
                            onStartInterval = viewModel::startInterval,
                            onStopInterval = viewModel.shooting.interval::stop,
                            onBracket = viewModel::shootBracket,
                            onStartRecording = viewModel.shooting::startRecording,
                            onStopRecording = viewModel.shooting::stopRecording,
                        )
                    },
                )
                MonitorSettingsGroup.Copying -> MonitorCopyingGroup(
                    copyShots = prefs.copyShots,
                    copyClips = prefs.copyClips,
                    copied = copied,
                    actions = remember(viewModel, onShowCopied) {
                        MonitorCopyingActions(
                            onCopyShots = viewModel::setCopyShots,
                            onCopyClips = viewModel::setCopyClips,
                            onShowCopied = onShowCopied,
                        )
                    },
                )
                MonitorSettingsGroup.Details -> MonitorDetailsGroup(state = state, onRawTest = viewModel::runRawTest)
            }
        }
    }
}

/** The shots and clips copied this session, laid over the picture. */
@Composable
internal fun MonitorShotsOverlay(viewModel: MonitorViewModel, sideways: Boolean, onDismiss: () -> Unit) {
    val copied by viewModel.shots.collectAsState()
    val latest by viewModel.latestShot.collectAsState()
    val thumbnails by viewModel.shotThumbnails.collectAsState()
    MonitorOverlay(sideways = sideways, onDismiss = onDismiss) {
        MonitorShotsPanel(copied = copied, latest = latest, thumbnails = thumbnails, onDone = onDismiss)
    }
}

/** The word on the portrait Copying row: what comes over in the mode the camera is in. */
internal fun copyingSummary(movieMode: Boolean, copyShots: Boolean, copyClips: Boolean): String = when {
    movieMode -> if (copyClips) "Each clip" else "Off for clips"
    else -> if (copyShots) "Each shot" else "Off"
}
