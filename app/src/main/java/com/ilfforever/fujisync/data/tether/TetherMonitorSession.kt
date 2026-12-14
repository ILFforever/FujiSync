package com.ilfforever.fujisync.data.tether

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.SystemClock
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.ptp.parseDeviceInfo
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import com.ilfforever.fujisync.data.usb.UsbPtpConnection
import com.ilfforever.fujisync.data.uvc.FrameStallTracker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.coroutineContext

enum class TetherPhase { Idle, Opening, Streaming, NotTetherMode, Refused, Error }

data class TetherSessionState(
    val phase: TetherPhase = TetherPhase.Idle,
    val modelName: String? = null,
    /** True while FujiSync holds USB control of the camera (handed back when Monitor closes). */
    val tookControl: Boolean = false,
    val readouts: TetherReadouts = TetherReadouts(),
    val frameSize: Pair<Int, Int>? = null,
    val error: String? = null,
)

/**
 * Live view from a body in USB tether mode, for the Monitor page.
 *
 * It holds the app's USB lock for as long as live view runs, so the recipe heartbeat waits
 * instead of claiming the interface under it. All camera calls run on one IO coroutine; frames
 * are decoded there and published as a [Bitmap].
 */
class TetherMonitorSession(
    private val usbManager: UsbManager,
    private val connectionFactory: UsbPtpConnection,
    private val usbMutex: Mutex,
) {
    private val _state = MutableStateFlow(TetherSessionState())
    val state: StateFlow<TetherSessionState> = _state.asStateFlow()

    private val _frame = MutableStateFlow<Bitmap?>(null)
    val frame: StateFlow<Bitmap?> = _frame.asStateFlow()

    val tracker = FrameStallTracker()

    private var job: Job? = null

    val running: Boolean get() = job?.isActive == true

    fun start(device: UsbDevice, scope: CoroutineScope) {
        if (running) return
        _state.value = TetherSessionState(phase = TetherPhase.Opening, modelName = device.productName)
        job = scope.launch(Dispatchers.IO) {
            usbMutex.withLock { run(device) }
        }
    }

    /** Stops live view. The camera is handed back on the IO thread once the current frame ends. */
    fun stop() {
        job?.cancel()
        job = null
        _state.update { if (it.phase == TetherPhase.Streaming || it.phase == TetherPhase.Opening) it.copy(phase = TetherPhase.Idle) else it }
    }

    private suspend fun run(device: UsbDevice) {
        if (!usbManager.hasPermission(device)) {
            fail(TetherPhase.Error, "USB access was not allowed.")
            return
        }
        val connection = connectionFactory.open(device)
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
        val start = runCatching { live.start() }.getOrElse {
            live.stop()
            fail(TetherPhase.Error, "The camera stopped answering over USB.")
            return
        }
        when (start) {
            LiveViewStart.NotTetherMode -> {
                fail(TetherPhase.NotTetherMode, null)
                return
            }
            is LiveViewStart.Refused -> {
                fail(TetherPhase.Refused, "The camera turned down live view (${start.responseName}).")
                return
            }
            is LiveViewStart.Started -> _state.update {
                it.copy(phase = TetherPhase.Streaming, tookControl = start.tookControl, error = null)
            }
        }

        val readouts = TetherReadoutReader(connection, info)
        tracker.begin(SystemClock.elapsedRealtime())
        var lastReadout = 0L
        var failures = 0
        try {
            while (true) {
                coroutineContext.ensureActive()
                val jpeg = try {
                    live.nextFrame().also { failures = 0 }
                } catch (e: Exception) {
                    if (++failures >= MAX_FAILURES) throw e
                    null
                }
                jpeg?.let(::publishFrame)

                val now = SystemClock.elapsedRealtime()
                if (now - lastReadout >= READOUT_EVERY_MS) {
                    lastReadout = now
                    runCatching { readouts.read() }.getOrNull()?.let { r -> _state.update { it.copy(readouts = r) } }
                }
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            fail(TetherPhase.Error, "The camera stopped answering over USB.")
        } finally {
            live.stop()
            _state.update { it.copy(tookControl = false) }
        }
    }

    private fun publishFrame(jpeg: ByteArray) {
        val bitmap = BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size) ?: return
        tracker.onFrame(SystemClock.elapsedRealtime())
        _frame.value = bitmap
        val size = bitmap.width to bitmap.height
        if (_state.value.frameSize != size) _state.update { it.copy(frameSize = size) }
    }

    private fun readDeviceInfo(connection: OpenPtpConnection): PtpDeviceInfo? = runCatching {
        val transaction = connection.executeCommand(PtpConstants.GET_DEVICE_INFO)
        transaction.data?.payload?.takeIf { transaction.isOk }?.let(::parseDeviceInfo)
    }.getOrNull()

    private fun fail(phase: TetherPhase, message: String?) {
        _state.update { it.copy(phase = phase, error = message, tookControl = false) }
    }

    private companion object {
        const val MAX_FAILURES = 3
        const val READOUT_EVERY_MS = 2_000L
    }
}
