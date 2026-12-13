package com.ilfforever.fujisync.ui.monitor

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.SystemClock
import android.view.Surface
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.uvc.COUNT_FRAMES
import com.ilfforever.fujisync.data.uvc.FeedHealth
import com.ilfforever.fujisync.data.uvc.UvcMonitorSession
import com.ilfforever.fujisync.data.uvc.UvcPhase
import com.ilfforever.fujisync.data.uvc.UvcRawBench
import com.ilfforever.fujisync.data.uvc.WebcamLog
import com.ilfforever.fujisync.data.uvc.UvcSessionState
import com.ilfforever.fujisync.data.uvc.UvcStreamOption
import com.ilfforever.fujisync.domain.repository.CameraRepository
import com.serenegiant.utils.UVCUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the Monitor page: finds a webcam-mode body, opens the UVC stream and watches frame
 * timing. Read only: nothing here talks PTP or writes to the camera.
 */
@HiltViewModel
class MonitorViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val usbManager: UsbManager,
    private val repository: CameraRepository,
) : ViewModel() {

    private val session: UvcMonitorSession

    private val _state = MutableStateFlow(MonitorUiState())
    val state: StateFlow<MonitorUiState> = _state.asStateFlow()

    private var foreground = false
    private var pollJob: Job? = null
    /** Fujifilm mode seen on the last USB scan, for the "wrong mode" hint. */
    private var scannedMode = CameraUsbMode.NotPlugged
    private var lastScanLine = ""
    private var lastStage: Any? = null
    private var scannedModel: String? = null

    init {
        WebcamLog.init(appContext)
        WebcamLog.i("MonitorViewModel created (camera permission: ${hasCameraPermission()})")
        // The library looks up the Application by reflection unless it is handed one.
        UVCUtils.init(appContext as Application)
        session = UvcMonitorSession(appContext, usbManager)
        viewModelScope.launch { session.state.collect { publish(it) } }
    }

    fun onForeground() {
        foreground = true
        WebcamLog.i("foreground (camera permission: ${hasCameraPermission()})")
        if (hasCameraPermission()) {
            session.resume()
            startPolling()
        }
        publish(session.state.value)
    }

    fun onBackground() {
        WebcamLog.i("background")
        foreground = false
        pollJob?.cancel()
        session.pause()
    }

    fun onCameraPermissionResult(granted: Boolean) {
        WebcamLog.i("CAMERA permission result: granted=$granted foreground=$foreground")
        if (granted && foreground) startPolling()
        publish(session.state.value)
    }

    fun onSurfaceReady(surface: Surface) = session.attachSurface(surface)

    fun onSurfaceGone(surface: Surface) = session.detachSurface(surface)

    fun choose(option: UvcStreamOption) = session.choose(option)

    fun restartFeed() = session.restartStream()

    /**
     * Pause the library stream and read the camera's video endpoint directly for a few seconds,
     * logging what arrives. A diagnostic for a stream that opens but shows nothing.
     */
    fun runRawTest() {
        val device = session.currentDevice() ?: run { WebcamLog.w("rawbench: no device selected"); return }
        viewModelScope.launch {
            WebcamLog.i("rawbench: pausing the library stream")
            session.pause()
            delay(800)
            withContext(Dispatchers.IO) { UvcRawBench(usbManager).run(device) }
            session.resume()
        }
    }

    /** Try the USB side again after a refused permission or an error. */
    fun retry() {
        WebcamLog.i("retry tapped")
        scanOnce(forceStart = true)
    }

    /**
     * Camera and microphone. Android will not open a USB camera that has a microphone for an app
     * without both, even though FujiSync records no sound.
     */
    fun hasCameraPermission(): Boolean =
        listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO).all {
            ContextCompat.checkSelfPermission(appContext, it) == PackageManager.PERMISSION_GRANTED
        }

    /**
     * Polls USB while the page is open: picks up a body switched into webcam mode, and keeps
     * the frame stats fresh (four times a second) while streaming.
     */
    private fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            var sinceScan = SCAN_EVERY_MS
            var sinceBeat = 0L
            var lastHealth: FeedHealth? = null
            while (isActive) {
                if (sinceScan >= SCAN_EVERY_MS) {
                    scanOnce(forceStart = false)
                    sinceScan = 0
                }
                if (session.state.value.phase == UvcPhase.Streaming) {
                    val measured = session.tracker.snapshot(SystemClock.elapsedRealtime())
                    // While frame counting is off there is nothing to judge health by, so show the picture clean.
                    val stats = if (COUNT_FRAMES) measured else measured.copy(health = FeedHealth.Live)
                    _state.update { it.copy(stats = stats) }
                    sinceBeat += TICK_MS
                    if (stats.health != lastHealth || sinceBeat >= HEARTBEAT_MS) {
                        WebcamLog.i("stream: health=${stats.health} frames=${stats.frames} fps=${"%.1f".format(stats.fps)} firstFrameMs=${stats.firstFrameMs} longestGapMs=${stats.longestGapMs}")
                        lastHealth = stats.health
                        sinceBeat = 0
                    }
                } else {
                    lastHealth = null
                    sinceBeat = 0
                }
                delay(TICK_MS)
                sinceScan += TICK_MS
            }
        }
    }

    private fun scanOnce(forceStart: Boolean) {
        val devices = runCatching { repository.scanUsb() }
            .onFailure { WebcamLog.e("USB scan failed", it) }
            .getOrDefault(emptyList())
        scannedMode = devices.firstOrNull()?.mode ?: CameraUsbMode.NotPlugged
        scannedModel = devices.firstOrNull()?.productName
        val webcam = devices.firstOrNull { it.mode == CameraUsbMode.Webcam }
        val phase = session.state.value.phase
        val idle = phase == UvcPhase.Idle || phase == UvcPhase.Detached
        val permission = hasCameraPermission()
        val summary = devices.joinToString { "${it.deviceName} vid=0x%04X pid=0x%04X mode=${it.mode}".format(it.vendorId, it.productId) }
            .ifEmpty { "no Fujifilm device on USB" }
        val decision = when {
            webcam == null -> "no webcam-mode device"
            !permission -> "waiting for CAMERA permission"
            !(idle || forceStart) -> "already $phase"
            else -> "starting the stream"
        }
        // Scans run every 1.5 s, so only log when the picture changed.
        val line = "scan: $summary | phase=$phase | $decision"
        if (line != lastScanLine || forceStart) {
            WebcamLog.i(line)
            lastScanLine = line
        }
        if (webcam != null && (idle || forceStart) && permission) {
            session.start(webcam.device)
        }
        publish(session.state.value)
    }

    private fun publish(s: UvcSessionState) {
        val stage = when {
            !hasCameraPermission() -> MonitorStage.NeedsCameraPermission
            s.phase == UvcPhase.Streaming -> MonitorStage.Streaming
            s.phase == UvcPhase.Opening -> MonitorStage.Opening
            s.phase == UvcPhase.Unsupported -> MonitorStage.Unsupported(s.wireFormats)
            s.phase == UvcPhase.PermissionDenied -> MonitorStage.UsbPermissionDenied
            s.phase == UvcPhase.Error -> MonitorStage.Failed(s.error ?: "The feed could not start.")
            scannedMode == CameraUsbMode.Ptp || scannedMode == CameraUsbMode.CardReader ||
                scannedMode == CameraUsbMode.Other -> MonitorStage.WrongMode(scannedMode, scannedModel)
            scannedMode == CameraUsbMode.Webcam -> MonitorStage.Opening
            else -> MonitorStage.NoCamera
        }
        if (stage != lastStage) {
            WebcamLog.i("page stage -> $stage (phase=${s.phase}, error=${s.error})")
            lastStage = stage
        }
        _state.update {
            it.copy(
                stage = stage,
                modelName = s.modelName,
                options = s.options,
                active = s.active,
                wireFormats = s.wireFormats,
                stats = if (stage == MonitorStage.Streaming) it.stats else null,
            )
        }
    }

    override fun onCleared() {
        WebcamLog.i("MonitorViewModel cleared")
        session.release()
    }

    private companion object {
        const val TICK_MS = 250L
        const val SCAN_EVERY_MS = 1_500L
        const val HEARTBEAT_MS = 2_000L
    }
}
