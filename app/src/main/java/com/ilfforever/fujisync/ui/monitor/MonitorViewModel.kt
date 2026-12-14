package com.ilfforever.fujisync.ui.monitor

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.SystemClock
import android.view.Surface
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ilfforever.fujisync.data.tether.TetherMonitorSession
import com.ilfforever.fujisync.data.tether.TetherPhase
import com.ilfforever.fujisync.data.usb.CameraHeartbeat
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.usb.FujiUsbDevice
import com.ilfforever.fujisync.data.usb.UsbPtpConnection
import com.ilfforever.fujisync.data.uvc.UvcMonitorSession
import com.ilfforever.fujisync.data.uvc.UvcPhase
import com.ilfforever.fujisync.data.uvc.UvcStreamOption
import com.ilfforever.fujisync.domain.repository.CameraRepository
import com.serenegiant.utils.UVCUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the Monitor page. A body in USB tether mode gets live view over PTP ([TetherMonitorSession]);
 * a body in webcam mode gets the UVC stream ([UvcMonitorSession]) as the fallback.
 *
 * The tether path sends PTP commands for live view and reads exposure values. It changes no
 * camera setting, and closes capture when the page goes to the background. The webcam path
 * sends no PTP at all.
 */
@HiltViewModel
class MonitorViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val usbManager: UsbManager,
    private val repository: CameraRepository,
    connectionFactory: UsbPtpConnection,
    heartbeat: CameraHeartbeat,
) : ViewModel() {

    private val uvc: UvcMonitorSession
    private val tether = TetherMonitorSession(usbManager, connectionFactory, heartbeat.usbMutex)

    private val _state = MutableStateFlow(MonitorUiState())
    val state: StateFlow<MonitorUiState> = _state.asStateFlow()

    /** The latest tether live view frame. Kept out of [state] so a frame does not copy the page state. */
    val tetherFrame: StateFlow<Bitmap?> = tether.frame

    /** Frame guides, exposure aids, scopes, peaking and LUT previews. All drawn on the phone. */
    val tools = MonitorToolsHolder(appContext, viewModelScope, tether.frame)

    private val _usbPermissionRequests = MutableSharedFlow<UsbDevice>(extraBufferCapacity = 1)
    /** The activity asks Android for USB access to these devices (tether mode). */
    val usbPermissionRequests: SharedFlow<UsbDevice> = _usbPermissionRequests.asSharedFlow()

    private var foreground = false
    private var pollJob: Job? = null
    private var source: MonitorSource? = null
    private var scannedMode = CameraUsbMode.NotPlugged
    private var scannedModel: String? = null
    /** Device name we already asked USB access for, so the dialog is not raised on every scan. */
    private var askedUsbFor: String? = null
    private var usbPermissionDenied = false

    init {
        // The library looks up the Application by reflection unless it is handed one.
        UVCUtils.init(appContext as Application)
        uvc = UvcMonitorSession(usbManager)
        viewModelScope.launch { uvc.state.collect { publish() } }
        viewModelScope.launch { tether.state.collect { publish() } }
    }

    fun onForeground() {
        foreground = true
        if (source == MonitorSource.Webcam && hasCameraPermission()) uvc.resume()
        startPolling()
        publish()
    }

    fun onBackground() {
        foreground = false
        pollJob?.cancel()
        uvc.pause()
        // Close capture so the camera is free for the next open.
        tether.stop()
        if (source == MonitorSource.Tether) source = null
        publish()
    }

    fun onCameraPermissionResult(granted: Boolean) {
        if (granted && foreground) scanOnce(forceStart = true)
        publish()
    }

    fun onUsbPermissionResult(granted: Boolean) {
        usbPermissionDenied = !granted
        if (granted && foreground) scanOnce(forceStart = true)
        publish()
    }

    fun onSurfaceReady(surface: Surface) = uvc.attachSurface(surface)

    fun onSurfaceGone(surface: Surface) = uvc.detachSurface(surface)

    fun choose(option: UvcStreamOption) = uvc.choose(option)

    fun restartFeed() {
        when (source) {
            MonitorSource.Tether -> {
                tether.stop()
                source = null
                scanOnce(forceStart = true)
            }
            else -> uvc.restartStream()
        }
    }

    /** Try again after a refused permission, a wrong mode or an error. */
    fun retry() {
        usbPermissionDenied = false
        askedUsbFor = null
        if (source == MonitorSource.Tether && !tether.running) source = null
        scanOnce(forceStart = true)
    }

    fun hasCameraPermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Polls USB while the page is open: picks up a body plugged in or switched to tether or webcam
     * mode, and keeps the frame stats fresh (four times a second) while the picture runs.
     */
    private fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            var sinceScan = SCAN_EVERY_MS
            while (isActive) {
                if (sinceScan >= SCAN_EVERY_MS) {
                    scanOnce(forceStart = false)
                    sinceScan = 0
                }
                refreshStats()
                delay(TICK_MS)
                sinceScan += TICK_MS
            }
        }
    }

    private fun refreshStats() {
        val now = SystemClock.elapsedRealtime()
        val stats = when {
            source == MonitorSource.Tether && tether.state.value.phase == TetherPhase.Streaming -> tether.tracker.snapshot(now)
            source == MonitorSource.Webcam && uvc.state.value.phase == UvcPhase.Streaming -> uvc.tracker.snapshot(now)
            else -> return
        }
        _state.update { it.copy(stats = stats) }
    }

    private fun scanOnce(forceStart: Boolean) {
        val devices = runCatching { repository.scanUsb() }.getOrDefault(emptyList())
        scannedMode = devices.firstOrNull()?.mode ?: CameraUsbMode.NotPlugged
        scannedModel = devices.firstOrNull()?.productName

        val ptp = devices.firstOrNull { it.mode == CameraUsbMode.Ptp }
        val webcam = devices.firstOrNull { it.mode == CameraUsbMode.Webcam }
        when {
            ptp != null -> startTether(ptp, forceStart)
            webcam != null -> startWebcam(webcam, forceStart)
            else -> {
                // Unplugged: let a late session wind down, and start fresh next time.
                tether.stop()
                source = null
                askedUsbFor = null
            }
        }
        publish()
    }

    private fun startTether(device: FujiUsbDevice, forceStart: Boolean) {
        if (source == MonitorSource.Webcam) uvc.pause()
        if (!usbManager.hasPermission(device.device)) {
            source = null
            if (askedUsbFor != device.deviceName && !usbPermissionDenied) {
                askedUsbFor = device.deviceName
                _usbPermissionRequests.tryEmit(device.device)
            }
            return
        }
        // A body that refused or is not in tether mode stays put until the user tries again.
        val settled = source == MonitorSource.Tether && tether.state.value.phase in SETTLED
        if (tether.running || (settled && !forceStart)) return
        source = MonitorSource.Tether
        tether.start(device.device, viewModelScope)
    }

    private fun startWebcam(device: FujiUsbDevice, forceStart: Boolean) {
        if (source == MonitorSource.Tether) tether.stop()
        source = MonitorSource.Webcam
        if (!hasCameraPermission()) return
        val phase = uvc.state.value.phase
        val idle = phase == UvcPhase.Idle || phase == UvcPhase.Detached
        if (idle || forceStart) uvc.start(device.device)
    }

    private fun publish() {
        val u = uvc.state.value
        val t = tether.state.value
        val stage = monitorStage(
            MonitorInputs(
                source = source,
                scannedMode = scannedMode,
                scannedModel = scannedModel,
                hasCameraPermission = hasCameraPermission(),
                usbPermissionDenied = usbPermissionDenied,
                uvc = u,
                tether = t,
            ),
        )
        val tethered = source == MonitorSource.Tether
        _state.update {
            it.copy(
                stage = stage,
                source = source,
                modelName = if (tethered) t.modelName else u.modelName,
                options = if (tethered) emptyList() else u.options,
                active = if (tethered) null else u.active,
                wireFormats = if (tethered) emptyList() else u.wireFormats,
                readouts = t.readouts,
                frameSize = t.frameSize,
                stats = if (stage == MonitorStage.Streaming) it.stats else null,
            )
        }
    }

    override fun onCleared() {
        tether.stop()
        uvc.release()
    }

    private companion object {
        const val TICK_MS = 250L
        const val SCAN_EVERY_MS = 1_500L
        val SETTLED = setOf(TetherPhase.NotTetherMode, TetherPhase.Refused, TetherPhase.Error)
    }
}
