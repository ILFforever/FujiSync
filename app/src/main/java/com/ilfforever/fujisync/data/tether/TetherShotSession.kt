package com.ilfforever.fujisync.data.tether

import android.graphics.Bitmap
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.SystemClock
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.PtpDeviceInfo
import com.ilfforever.fujisync.data.ptp.parseDeviceInfo
import com.ilfforever.fujisync.data.ptp.ptpResponseName
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import com.ilfforever.fujisync.data.usb.PtpEventCodes
import com.ilfforever.fujisync.data.usb.UsbPtpConnection
import com.ilfforever.fujisync.data.usb.pollEvent
import com.ilfforever.fujisync.data.uvc.WebcamLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.coroutines.coroutineContext

/**
 * Tether shooting: while the page is open, every shot taken on a body in USB TETHER SHOOTING
 * AUTO is pulled onto the phone as it is taken.
 *
 * It notices a new shot two ways, because Fujifilm bodies are known to skip the standard event:
 * an ObjectAdded event on the interrupt endpoint when the camera sends one, and a poll of the
 * camera's object list about once a second (what libgphoto2 does for Fujifilm). Only shots taken
 * after the page opened are pulled; older files are left alone.
 *
 * Read-only: no camera setting is written, nothing is deleted from the camera, and control is
 * never taken from the body (the shutter stays on the camera). It holds the app's USB lock while
 * it runs, so the recipe heartbeat waits instead of claiming the interface under it.
 */
class TetherShotSession(
    private val usbManager: UsbManager,
    private val connectionFactory: UsbPtpConnection,
    private val usbMutex: Mutex,
    private val store: TetherShotStore,
) {
    private val _state = MutableStateFlow(TetherShotState())
    val state: StateFlow<TetherShotState> = _state.asStateFlow()

    private val _thumbnails = MutableStateFlow<Map<Int, Bitmap>>(emptyMap())
    /** Small pictures for the list, by object handle. Kept for the newest [MAX_SHOTS] shots. */
    val thumbnails: StateFlow<Map<Int, Bitmap>> = _thumbnails.asStateFlow()

    private val _latest = MutableStateFlow<ShotPicture?>(null)
    /** A screen-sized picture of the newest shot that has one. */
    val latest: StateFlow<ShotPicture?> = _latest.asStateFlow()

    private var job: Job? = null

    val running: Boolean get() = job?.isActive == true

    fun start(device: UsbDevice, scope: CoroutineScope) {
        if (running) return
        val previous = job
        _state.update { it.copy(phase = ShotWatchPhase.Opening, modelName = device.productName ?: it.modelName, error = null) }
        job = scope.launch(Dispatchers.IO) {
            previous?.cancelAndJoin()
            usbMutex.withLock { run(device) }
        }
    }

    /** Stops watching. Shots already received stay listed until the page closes. */
    fun stop() {
        job?.cancel()
        job = null
        _state.update {
            if (it.phase == ShotWatchPhase.Watching || it.phase == ShotWatchPhase.Opening) it.copy(phase = ShotWatchPhase.Idle) else it
        }
    }

    /** Stops, and forgets a wrong mode or an error, so the next camera plugged in starts fresh. */
    fun reset() {
        stop()
        _state.update { it.copy(phase = ShotWatchPhase.Idle, error = null) }
    }

    private val sink = object : ShotSink {
        override fun upsert(shot: IncomingShot) {
            _state.update { state ->
                val kept = state.shots.firstOrNull { it.handle == shot.handle }
                val shots = if (kept == null) {
                    listOf(shot) + state.shots
                } else {
                    val merged = shot.copy(arrivedAtMillis = kept.arrivedAtMillis)
                    state.shots.map { if (it.handle == shot.handle) merged else it }
                }
                state.copy(shots = shots.take(MAX_SHOTS))
            }
        }

        override fun thumbnail(handle: Int, bitmap: Bitmap) {
            val keep = _state.value.shots.map { it.handle }.toSet() + handle
            _thumbnails.update { (it + (handle to bitmap)).filterKeys { key -> key in keep } }
        }

        override fun latest(handle: Int, bitmap: Bitmap) {
            // Shots are received one at a time in the order they came, so the last picture is the newest.
            _latest.value = ShotPicture(handle, bitmap)
        }
    }

    private suspend fun run(device: UsbDevice) {
        if (!usbManager.hasPermission(device)) return fail(ShotWatchPhase.Error, "USB access was not allowed.")
        val connection = connectionFactory.open(device)
            ?: return fail(ShotWatchPhase.Error, "The camera's USB connection could not be opened.")
        connection.use {
            if (!runCatching { connection.openSession() }.getOrDefault(false)) {
                return fail(ShotWatchPhase.Error, "The camera did not accept a USB session.")
            }
            try {
                val info = readDeviceInfo(connection)
                    ?: return fail(ShotWatchPhase.Error, "The camera did not say what it supports.")
                _state.update { it.copy(modelName = info.model.ifBlank { it.modelName }) }
                // RAW CONV. mode answers the recipe properties but offers no capture, so the
                // live view opcode tells the two modes apart, as on the Monitor page.
                if (!info.supportsOperation(TetherProtocol.INITIATE_OPEN_CAPTURE)) {
                    return fail(ShotWatchPhase.NotTetherMode, null)
                }
                watch(connection)
            } finally {
                runCatching { connection.closeSession() }
            }
        }
    }

    private suspend fun watch(connection: OpenPtpConnection) {
        val tracker = NewShotTracker()
        val receiver = ShotReceiver(connection, store, tracker, sink)
        val baseline = listHandles(connection)
            ?: return fail(ShotWatchPhase.Error, "The camera did not list its files.")
        tracker.setBaseline(baseline)
        WebcamLog.i("shots: watching, ${baseline.size} object(s) already on the camera are left alone (events ${if (connection.interruptIn != null) "on" else "off"})")
        _state.update { it.copy(phase = ShotWatchPhase.Watching, error = null) }

        var lastPoll = 0L
        var failures = 0
        while (true) {
            coroutineContext.ensureActive()
            try {
                val event = connection.pollEvent(EVENT_WAIT_MS)
                var pollNow = false
                if (event != null) {
                    WebcamLog.d("shots: event 0x%04X %s".format(event.code, event.params.joinToString { "0x%08X".format(it) }))
                    if (event.code in PtpEventCodes.OBJECT_ADDED_CODES) {
                        event.firstParam?.takeIf(tracker::claim)?.let(receiver::receive)
                    }
                    // Capture complete or a Fuji event: check the list right away for the rest (RAW+JPEG).
                    pollNow = true
                }
                val now = SystemClock.elapsedRealtime()
                if (pollNow || now - lastPoll >= POLL_EVERY_MS) {
                    lastPoll = now
                    val handles = listHandles(connection).orEmpty()
                    for (handle in tracker.unseen(handles)) {
                        coroutineContext.ensureActive()
                        if (tracker.claim(handle)) receiver.receive(handle)
                    }
                }
                failures = 0
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                failures++
                WebcamLog.w("shots: USB error ($failures/$MAX_FAILURES): ${e.message}")
                if (failures >= MAX_FAILURES) return fail(ShotWatchPhase.Error, "The camera stopped answering over USB.")
                delay(ERROR_RETRY_DELAY_MS)
            }
        }
    }

    /** Every object handle the camera lists, across all its storage. Null when it refuses. */
    private fun listHandles(connection: OpenPtpConnection): List<Int>? {
        val tx = connection.executeCommand(
            code = PtpConstants.GET_OBJECT_HANDLES,
            params = listOf(ALL_STORAGE, 0, 0),
            timeoutMs = PtpConstants.STANDARD_TIMEOUT_MS * 2,
        )
        if (!tx.isOk) {
            WebcamLog.w("shots: GetObjectHandles answered ${ptpResponseName(tx.response.code)}")
            return null
        }
        return readUInt32Array(tx.data?.payload ?: ByteArray(0))
    }

    private fun readUInt32Array(payload: ByteArray): List<Int> {
        if (payload.size < Int.SIZE_BYTES) return emptyList()
        val buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count <= 0 || count.toLong() * Int.SIZE_BYTES > buffer.remaining()) return emptyList()
        return List(count) { buffer.int }
    }

    private fun readDeviceInfo(connection: OpenPtpConnection): PtpDeviceInfo? = runCatching {
        val tx = connection.executeCommand(PtpConstants.GET_DEVICE_INFO)
        tx.data?.payload?.takeIf { tx.isOk }?.let(::parseDeviceInfo)
    }.getOrNull()

    private fun fail(phase: ShotWatchPhase, message: String?) {
        _state.update { it.copy(phase = phase, error = message) }
    }

    private companion object {
        const val ALL_STORAGE = 0xFFFFFFFF.toInt()
        const val EVENT_WAIT_MS = 250
        const val POLL_EVERY_MS = 1_000L
        const val MAX_FAILURES = 5
        const val ERROR_RETRY_DELAY_MS = 300L
        const val MAX_SHOTS = 60
    }
}
