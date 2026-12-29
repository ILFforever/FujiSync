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
import com.ilfforever.fujisync.data.monitor.MonitorPrefs
import com.ilfforever.fujisync.data.monitor.MonitorPrefsStore
import com.ilfforever.fujisync.data.tether.LiveViewQuality
import com.ilfforever.fujisync.data.tether.LiveViewSize
import com.ilfforever.fujisync.data.tether.TetherExposureControl
import com.ilfforever.fujisync.data.tether.TetherMonitorSession
import com.ilfforever.fujisync.data.tether.ShotPicture
import com.ilfforever.fujisync.data.tether.TetherPhase
import com.ilfforever.fujisync.data.tether.TetherShotState
import com.ilfforever.fujisync.data.tether.TetherShotStore
import com.ilfforever.fujisync.data.usb.CameraSessionManager
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.usb.FujiUsbDevice
import com.ilfforever.fujisync.data.usb.UsbPtpConnection
import com.ilfforever.fujisync.data.uvc.COUNT_FRAMES
import com.ilfforever.fujisync.data.uvc.FeedHealth
import com.ilfforever.fujisync.data.uvc.UvcMonitorSession
import com.ilfforever.fujisync.data.uvc.UvcPhase
import com.ilfforever.fujisync.data.uvc.UvcRawBench
import com.ilfforever.fujisync.data.uvc.WebcamLog
import com.ilfforever.fujisync.data.uvc.UvcStreamOption
import com.ilfforever.fujisync.domain.repository.CameraRepository
import com.serenegiant.utils.UVCUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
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
 * The tether path runs live view, the shutter and the exposure controls, and copies new shots
 * to the phone as they are taken. It closes capture when the page goes to the background. The
 * webcam path sends no PTP at all.
 */
@HiltViewModel
class MonitorViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val usbManager: UsbManager,
    private val repository: CameraRepository,
    connectionFactory: UsbPtpConnection,
    sessionManager: CameraSessionManager,
) : ViewModel() {

    private val uvc: UvcMonitorSession
    private val tether = TetherMonitorSession(usbManager, connectionFactory, sessionManager, TetherShotStore(appContext))

    private val prefsStore = MonitorPrefsStore(appContext)
    private val _prefs = MutableStateFlow(prefsStore.load())
    /** Copying and keep-the-screen-on, as set on the Monitor settings. */
    val prefs: StateFlow<MonitorPrefs> = _prefs.asStateFlow()

    /** Shots and clips copied to the phone while the page is open, newest first. */
    val shots: StateFlow<TetherShotState> = tether.shots.state
    val shotThumbnails: StateFlow<Map<Int, Bitmap>> = tether.shots.thumbnails
    val latestShot: StateFlow<ShotPicture?> = tether.shots.latest

    private val _state = MutableStateFlow(MonitorUiState())
    val state: StateFlow<MonitorUiState> = _state.asStateFlow()

    /** The latest tether live view frame. Kept out of [state] so a frame does not copy the page state. */
    val tetherFrame: StateFlow<Bitmap?> = tether.frame

    /** Frame guides, exposure aids, scopes, peaking, LUT previews and punch-in. All drawn on the phone. */
    val tools = MonitorToolsHolder(appContext, viewModelScope, tether.frame)

    /** The interval shooter and recording the live picture to the phone. */
    val shooting = MonitorShootingHolder(appContext, viewModelScope, tether.frame, shoot = tether::triggerShutter)

    private val _usbPermissionRequests = MutableSharedFlow<UsbDevice>(extraBufferCapacity = 1)
    /** The activity asks Android for USB access to these devices (tether mode). */
    val usbPermissionRequests: SharedFlow<UsbDevice> = _usbPermissionRequests.asSharedFlow()

    private var foreground = false
    private var pollJob: Job? = null
    private var source: MonitorSource? = null
    private var scannedMode = CameraUsbMode.NotPlugged
    private var lastScanLine = ""
    private var lastStage: Any? = null
    private var scannedModel: String? = null
    /** Device name we already asked USB access for, so the dialog is not raised on every scan. */
    private var askedUsbFor: String? = null
    private var usbPermissionDenied = false

    init {
        WebcamLog.init(appContext)
        WebcamLog.i("MonitorViewModel created (camera permission: ${hasCameraPermission()})")
        // The library looks up the Application by reflection unless it is handed one.
        UVCUtils.init(appContext as Application)
        uvc = UvcMonitorSession(appContext, usbManager)
        applyPrefs(_prefs.value)
        viewModelScope.launch { uvc.state.collect { publish() } }
        viewModelScope.launch { tether.state.collect { publish() } }
    }

    fun onForeground() {
        foreground = true
        WebcamLog.i("foreground (camera permission: ${hasCameraPermission()})")
        if (source == MonitorSource.Webcam && hasCameraPermission()) uvc.resume()
        startPolling()
        publish()
    }

    fun onBackground() {
        WebcamLog.i("background")
        foreground = false
        pollJob?.cancel()
        uvc.pause()
        shooting.stopAll()
        // Close capture so the camera is free for the next open.
        tether.stop()
        if (source == MonitorSource.Tether) source = null
        publish()
    }

    fun onCameraPermissionResult(granted: Boolean) {
        WebcamLog.i("CAMERA permission result: granted=$granted foreground=$foreground")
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

    fun triggerShutter() = tether.triggerShutter()

    fun toggleMovieRecord() = tether.toggleMovieRecord()

    fun triggerAf() = tether.triggerAf()

    /** A tap on the picture, as 0 to 1 of the picture area, mapped through any punch-in to the frame. */
    fun tapToFocus(nx: Float, ny: Float) {
        val (fx, fy) = tools.punchIn.value.toFrame(nx, ny)
        tether.tapToFocus(fx, fy)
    }

    /** Shoots an exposure bracket with the frames and step set on the Shooting settings. */
    fun shootBracket() = tether.bracket(_prefs.value.bracketFrames, _prefs.value.bracketStepThirds)

    /** Starts the interval shooter with the timing set on the Shooting settings. */
    fun startInterval() = shooting.interval.start(_prefs.value.intervalSeconds, _prefs.value.intervalShots)

    fun openExposurePicker(control: TetherExposureControl) = tether.openExposurePicker(control)

    fun dismissExposurePicker() = tether.dismissExposurePicker()

    fun selectExposureOption(control: TetherExposureControl, payload: ByteArray) =
        tether.selectExposureOption(control, payload)

    fun setLiveViewSize(size: LiveViewSize) = tether.setLiveViewSize(size)

    fun setLiveViewQuality(quality: LiveViewQuality) = tether.setLiveViewQuality(quality)

    fun clearActionStatus() = tether.clearActionStatus()

    fun setCopyShots(on: Boolean) = updatePrefs { it.copy(copyShots = on) }

    fun setCopyClips(on: Boolean) = updatePrefs { it.copy(copyClips = on) }

    fun setKeepScreenOn(on: Boolean) = updatePrefs { it.copy(keepScreenOn = on) }

    fun updatePrefs(change: (MonitorPrefs) -> MonitorPrefs) {
        val next = change(_prefs.value)
        _prefs.value = next
        prefsStore.save(next)
        applyPrefs(next)
    }

    private fun applyPrefs(value: MonitorPrefs) {
        tether.copyShots = value.copyShots
        tether.copyClips = value.copyClips
    }

    /**
     * Pause the library stream and read the camera's video endpoint directly for a few seconds,
     * logging what arrives. A diagnostic for a stream that opens but shows nothing.
     */
    fun runRawTest() {
        val device = uvc.currentDevice() ?: run { WebcamLog.w("rawbench: no device selected"); return }
        viewModelScope.launch {
            WebcamLog.i("rawbench: pausing the library stream")
            uvc.pause()
            delay(800)
            withContext(Dispatchers.IO) { UvcRawBench(usbManager).run(device) }
            uvc.resume()
        }
    }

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
        WebcamLog.i("retry tapped")
        usbPermissionDenied = false
        askedUsbFor = null
        if (source == MonitorSource.Tether && !tether.running) source = null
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
     * Polls USB while the page is open: picks up a body plugged in or switched to tether or webcam
     * mode, and keeps the frame stats fresh (four times a second) while the picture runs.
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
                val stats = refreshStats()
                if (stats != null) {
                    sinceBeat += TICK_MS
                    if (stats.health != lastHealth || sinceBeat >= HEARTBEAT_MS) {
                        WebcamLog.i("stream: source=$source health=${stats.health} frames=${stats.frames} fps=${"%.1f".format(stats.fps)} firstFrameMs=${stats.firstFrameMs} longestGapMs=${stats.longestGapMs}")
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

    private fun refreshStats(): com.ilfforever.fujisync.data.uvc.FeedStats? {
        val now = SystemClock.elapsedRealtime()
        val stats = when {
            source == MonitorSource.Tether && tether.state.value.phase == TetherPhase.Streaming -> tether.tracker.snapshot(now)
            source == MonitorSource.Webcam && uvc.state.value.phase == UvcPhase.Streaming -> {
                val measured = uvc.tracker.snapshot(now)
                // While frame counting is off there is nothing to judge health by, so show the picture clean.
                if (COUNT_FRAMES) measured else measured.copy(health = FeedHealth.Live)
            }
            else -> return null
        }
        _state.update { it.copy(stats = stats) }
        return stats
    }

    private fun scanOnce(forceStart: Boolean) {
        val devices = runCatching { repository.scanUsb() }
            .onFailure { WebcamLog.e("USB scan failed", it) }
            .getOrDefault(emptyList())
        scannedMode = devices.firstOrNull()?.mode ?: CameraUsbMode.NotPlugged
        scannedModel = devices.firstOrNull()?.productName

        val ptp = devices.firstOrNull { it.mode == CameraUsbMode.Ptp }
        val webcam = devices.firstOrNull { it.mode == CameraUsbMode.Webcam }
        val summary = devices.joinToString { "${it.deviceName} vid=0x%04X pid=0x%04X mode=${it.mode}".format(it.vendorId, it.productId) }
            .ifEmpty { "no Fujifilm device on USB" }
        val line = "scan: $summary | source=$source | tether=${tether.state.value.phase} | uvc=${uvc.state.value.phase}"
        if (line != lastScanLine || forceStart) {
            WebcamLog.i(line)
            lastScanLine = line
        }
        when {
            ptp != null -> startTether(ptp, forceStart)
            webcam != null -> startWebcam(webcam, forceStart)
            else -> {
                // Unplugged: let a late session wind down, and start fresh next time.
                shooting.stopAll()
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
        if (stage != lastStage) {
            WebcamLog.i("page stage -> $stage (source=$source, tether=${t.phase}, uvc=${u.phase})")
            lastStage = stage
        }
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
                liveViewSettings = t.liveViewSettings,
                exposurePicker = t.exposurePicker,
                actionStatus = t.actionStatus,
                stats = if (stage == MonitorStage.Streaming) it.stats else null,
            )
        }
    }

    override fun onCleared() {
        WebcamLog.i("MonitorViewModel cleared")
        shooting.stopAll()
        tether.stop()
        uvc.release()
    }

    private companion object {
        const val TICK_MS = 250L
        const val SCAN_EVERY_MS = 1_500L
        const val HEARTBEAT_MS = 2_000L
        val SETTLED = setOf(TetherPhase.NotTetherMode, TetherPhase.Refused, TetherPhase.Error)
    }
}
