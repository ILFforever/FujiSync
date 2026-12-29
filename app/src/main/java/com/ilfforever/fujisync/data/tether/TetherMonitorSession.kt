package com.ilfforever.fujisync.data.tether

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.SystemClock
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.ptp.parseDeviceInfo
import com.ilfforever.fujisync.data.usb.CameraSessionManager
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import com.ilfforever.fujisync.data.usb.UsbPtpConnection
import com.ilfforever.fujisync.data.uvc.FrameStallTracker
import com.ilfforever.fujisync.data.uvc.WebcamLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

/**
 * Live view and tether controls from a body in USB tether mode, for the Monitor page.
 *
 * It holds the app's USB lock for as long as live view runs, so the recipe heartbeat waits
 * instead of claiming the interface under it. All camera calls (frames, readouts, controls and
 * copying new shots) run sequentially on one IO coroutine; frames are decoded there and
 * published as a [Bitmap]. Shots and clips copied to the phone are listed in [shots].
 */
class TetherMonitorSession(
    private val usbManager: UsbManager,
    private val connectionFactory: UsbPtpConnection,
    private val sessionManager: CameraSessionManager,
    private val store: TetherShotStore,
) {
    /** Shots and clips copied to the phone while the page is open. */
    val shots = ShotFeed()

    /** Copy each still to the phone as it is taken. Set from the Monitor settings. */
    @Volatile var copyShots: Boolean = true

    /** Copy each clip to the phone once recording stops. Off unless the user turns it on. */
    @Volatile var copyClips: Boolean = false

    private val _state = MutableStateFlow(TetherSessionState())
    val state: StateFlow<TetherSessionState> = _state.asStateFlow()

    private val _frame = MutableStateFlow<Bitmap?>(null)
    val frame: StateFlow<Bitmap?> = _frame.asStateFlow()

    val tracker = FrameStallTracker()

    private var job: Job? = null
    private var commands = Channel<TetherCommand>(Channel.BUFFERED)

    val running: Boolean get() = job?.isActive == true

    fun start(device: UsbDevice, scope: CoroutineScope) {
        if (running) return
        val previous = job
        commands.close()
        commands = Channel(Channel.BUFFERED)
        _state.value = TetherSessionState(phase = TetherPhase.Opening, modelName = device.productName)
        job = scope.launch(Dispatchers.IO) {
            previous?.cancelAndJoin()
            sessionManager.withExclusiveUsb { run(device) }
        }
    }

    /** Stops live view. Capture is closed on the IO thread once the current frame ends. */
    fun stop() {
        job?.cancel()
        job = null
        commands.close()
        _state.update {
            if (it.phase == TetherPhase.Streaming || it.phase == TetherPhase.Opening) {
                it.copy(phase = TetherPhase.Idle, exposurePicker = null, actionStatus = null)
            } else {
                it.copy(exposurePicker = null, actionStatus = null)
            }
        }
    }

    fun triggerShutter() {
        commands.trySend(TetherCommand.TriggerShutter)
    }

    fun toggleMovieRecord() {
        commands.trySend(TetherCommand.ToggleMovieRecord)
    }

    fun triggerAf() {
        commands.trySend(TetherCommand.TriggerAf)
    }

    fun tapToFocus(nx: Float, ny: Float) {
        commands.trySend(TetherCommand.TapToFocus(nx, ny))
    }

    fun openExposurePicker(control: TetherExposureControl) {
        _state.update { it.copy(exposurePicker = TetherExposurePickerState(control = control, loading = true)) }
        commands.trySend(TetherCommand.OpenExposurePicker(control))
    }

    fun dismissExposurePicker() {
        _state.update { it.copy(exposurePicker = null) }
    }

    fun selectExposureOption(control: TetherExposureControl, payload: ByteArray) {
        _state.update { it.copy(exposurePicker = null) }
        commands.trySend(TetherCommand.SelectExposureOption(control, payload))
    }

    fun setLiveViewSize(size: LiveViewSize) {
        commands.trySend(TetherCommand.SetLiveViewSize(size))
    }

    fun setLiveViewQuality(quality: LiveViewQuality) {
        commands.trySend(TetherCommand.SetLiveViewQuality(quality))
    }

    /** Shoots an exposure bracket of [frames] shots [stepThirds] thirds of a stop apart. Stills only. */
    fun bracket(frames: Int, stepThirds: Int) {
        commands.trySend(TetherCommand.Bracket(frames, stepThirds))
    }

    fun clearActionStatus() {
        _state.update { it.copy(actionStatus = null) }
    }

    private suspend fun run(device: UsbDevice) {
        if (!usbManager.hasPermission(device)) {
            fail(TetherPhase.Error, "USB access was not allowed.")
            return
        }
        val connection = connectionFactory.open(device, tolerant = true)
        if (connection == null) {
            fail(TetherPhase.Error, "The camera's USB connection could not be opened.")
            return
        }
        connection.use {
            if (!runCatching { connection.openSession() }.getOrDefault(false)) {
                fail(TetherPhase.Error, "The camera did not accept a USB session.")
                return
            }
            try {
                val info = readDeviceInfo(connection)
                if (info == null) {
                    fail(TetherPhase.Error, "The camera did not say what it supports.")
                    return
                }
                _state.update { it.copy(modelName = info.model.ifBlank { it.modelName }) }
                stream(connection, info)
            } finally {
                runCatching { connection.closeSession() }
            }
        }
    }

    private suspend fun stream(connection: OpenPtpConnection, info: PtpDeviceInfo) {
        val live = FujiLiveView(connection, info)
        val streamContext = coroutineContext
        val watcher = ShotWatcher(connection, store, shots, stillRunning = { streamContext.isActive })
        var start = runCatching { live.start() }.getOrElse {
            live.stop()
            fail(TetherPhase.Error, "The camera stopped answering over USB.")
            return
        }
        // X-H2 returns 0xA002 on InitiateOpenCapture if un-deleted shots are sitting in its RAM
        // tether buffer. Drain and release them, then retry live view once.
        if (start is LiveViewStart.Refused && start.responseCode == TetherProtocol.RESPONSE_FUJI_BUFFER_OR_STATE) {
            WebcamLog.w("tether: live view refused with 0xA002, checking for pending tether buffer shots")
            val drained = runCatching { watcher.drainPending() }.getOrDefault(0)
            coroutineContext.ensureActive()
            if (drained > 0) {
                WebcamLog.i("tether: drained $drained pending shot(s), retrying live view")
                start = runCatching { live.start() }.getOrElse {
                    live.stop()
                    fail(TetherPhase.Error, "The camera stopped answering over USB.")
                    return
                }
            }
        }
        when (start) {
            LiveViewStart.NotTetherMode -> {
                fail(TetherPhase.NotTetherMode, null)
                return
            }
            is LiveViewStart.Refused -> {
                val hint = if (start.wasBusy) " If it keeps saying busy, unplug the camera and plug it back in." else ""
                fail(TetherPhase.Refused, "The camera turned down live view (${start.responseName}).$hint")
                return
            }
            LiveViewStart.Started -> _state.update { it.copy(phase = TetherPhase.Streaming, error = null) }
        }

        val readouts = TetherReadoutReader(connection, info)
        val controls = TetherControls(connection, info)
        val runner = TetherCommandRunner(controls, TetherExposureSettings(connection, info), live, _state, ::fail)
        runCatching { controls.readLiveViewSettings() }.getOrNull()?.let { lv ->
            _state.update { it.copy(liveViewSettings = lv) }
        }

        tracker.begin(SystemClock.elapsedRealtime())
        var lastReadout = 0L
        var lastFrameAt = SystemClock.elapsedRealtime()
        var stallRecoveries = 0
        var failures = 0
        var firstFailureAt = 0L
        try {
            while (true) {
                coroutineContext.ensureActive()

                // Process any queued user control commands between frames so they never collide on USB.
                var forceReadout = false
                var pollShotsNow = false
                while (true) {
                    val cmd = commands.tryReceive().getOrNull() ?: break
                    if (cmd is TetherCommand.TriggerShutter) pollShotsNow = true
                    if (runner.run(cmd)) forceReadout = true
                }

                val jpeg = try {
                    live.nextFrame().also { failures = 0 }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    if (failures == 0) firstFailureAt = SystemClock.elapsedRealtime()
                    failures++
                    val silentMs = SystemClock.elapsedRealtime() - firstFailureAt
                    WebcamLog.w("tether: frame read error #$failures, camera silent for $silentMs ms (gives up at $SILENCE_LIMIT_MS ms): ${e.message}")
                    if (silentMs >= SILENCE_LIMIT_MS) throw e
                    delay(ERROR_RETRY_DELAY_MS)
                    null
                }
                val now = SystemClock.elapsedRealtime()
                if (jpeg != null) {
                    lastFrameAt = now
                    stallRecoveries = 0
                    publishFrame(jpeg)
                } else if (now - lastFrameAt >= STALL_RECOVERY_MS) {
                    lastFrameAt = now
                    stallRecoveries++
                    pollShotsNow = true
                    if (stallRecoveries == 1) {
                        WebcamLog.w("tether: no frame for ${STALL_RECOVERY_MS}ms, nudging buffer")
                        live.nudgeBuffer()
                    } else {
                        WebcamLog.w("tether: stream still stalled, reopening open capture")
                        live.stop()
                        if (live.start() != LiveViewStart.Started) {
                            throw IllegalStateException("Live view did not restart after stall.")
                        }
                        stallRecoveries = 0
                    }
                }

                val interval = if (_state.value.readouts.isRecording) RECORDING_READOUT_MS else READOUT_EVERY_MS
                if (forceReadout || now - lastReadout >= interval) {
                    lastReadout = now
                    runCatching { readouts.read() }.getOrNull()?.let { r -> _state.update { it.copy(readouts = r) } }
                }

                // A clip only lands on the card once recording stops, so there is nothing to look for meanwhile.
                val current = _state.value.readouts
                if (!current.isRecording) watcher.step(if (current.movieMode) copyClips else copyShots, forcePoll = pollShotsNow)
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            fail(TetherPhase.Error, "The camera stopped answering over USB.")
        } finally {
            live.stop()
            shots.setPhase(ShotWatchPhase.Idle)
        }
    }

    private fun publishFrame(jpeg: ByteArray) {
        val bitmap = BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size) ?: return
        tracker.onFrame(SystemClock.elapsedRealtime())
        _frame.value = bitmap
        val size = bitmap.width to bitmap.height
        if (_state.value.frameSize != size) {
            WebcamLog.i("tether: frame size -> ${size.first}x${size.second} (${jpeg.size / 1024} KB)")
            _state.update { it.copy(frameSize = size) }
        }
    }

    private fun readDeviceInfo(connection: OpenPtpConnection): PtpDeviceInfo? = runCatching {
        val transaction = connection.executeCommand(PtpConstants.GET_DEVICE_INFO)
        transaction.data?.payload?.takeIf { transaction.isOk }?.let(::parseDeviceInfo)
    }.getOrNull()

    private fun fail(phase: TetherPhase, message: String?) {
        _state.update { it.copy(phase = phase, error = message, exposurePicker = null) }
    }

    private companion object {
        /** The camera can go quiet for a few seconds while it writes a shot; only give up after this long. */
        const val SILENCE_LIMIT_MS = 10_000L
        const val ERROR_RETRY_DELAY_MS = 150L
        const val STALL_RECOVERY_MS = 2_500L
        const val READOUT_EVERY_MS = 2_000L
        const val RECORDING_READOUT_MS = 1_000L
    }
}
