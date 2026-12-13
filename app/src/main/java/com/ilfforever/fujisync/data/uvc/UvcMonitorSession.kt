package com.ilfforever.fujisync.data.uvc

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.SystemClock
import android.view.Surface
import androidx.core.content.ContextCompat
import com.herohan.uvcapp.CameraException
import com.herohan.uvcapp.CameraHelper
import com.herohan.uvcapp.ICameraHelper
import com.ilfforever.fujisync.data.usb.isFujiWebcam
import com.ilfforever.fujisync.data.usb.webcamModelName
import com.serenegiant.usb.IFrameCallback
import com.serenegiant.usb.Size
import com.serenegiant.usb.UVCCamera
import com.serenegiant.usb.UVCParam
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val PERMISSION_ACTION = "com.ilfforever.fujisync.USB_WEBCAM_PERMISSION"

/** Experiment switch: count frames through the library's raw frame callback. */
internal const val COUNT_FRAMES = false

enum class UvcPhase { Idle, Opening, Streaming, Unsupported, PermissionDenied, Detached, Error }

data class UvcSessionState(
    val phase: UvcPhase = UvcPhase.Idle,
    val modelName: String? = null,
    val options: List<UvcStreamOption> = emptyList(),
    val active: UvcStreamOption? = null,
    val wireFormats: List<UvcDescriptorFormat> = emptyList(),
    val error: String? = null,
)

/**
 * One UVC preview of a Fujifilm body in webcam mode, built on UVCAndroid's [CameraHelper].
 *
 * This path only reads video. It sends no PTP command and changes no camera setting; the only
 * requests it makes are the standard UVC stream negotiation (format, size, frame interval).
 * The library calls back on the main thread; frames arrive on its native thread.
 */
class UvcMonitorSession(
    private val context: Context,
    private val usbManager: UsbManager,
    val tracker: FrameStallTracker = FrameStallTracker(),
) {
    private val _state = MutableStateFlow(UvcSessionState())
    val state: StateFlow<UvcSessionState> = _state.asStateFlow()

    private var helper: ICameraHelper? = null
    private var device: UsbDevice? = null
    private var surface: Surface? = null
    private var surfaceAdded = false
    private var cameraOpen = false
    /** The user's pick survives reconnects; null means use the default. */
    private var chosen: UvcStreamOption? = null

    private var framesSinceBegin = 0
    private var beganAt = 0L

    private fun beginTracking() {
        beganAt = SystemClock.elapsedRealtime()
        framesSinceBegin = 0
        tracker.begin(beganAt)
    }

    private val frameCallback = IFrameCallback {
        val now = SystemClock.elapsedRealtime()
        framesSinceBegin++
        if (framesSinceBegin == 1) WebcamLog.i("first frame after ${now - beganAt} ms")
        else if (framesSinceBegin % 300 == 0) WebcamLog.d("$framesSinceBegin frames so far")
        tracker.onFrame(now)
    }

    fun start(target: UsbDevice) {
        val busy = _state.value.phase == UvcPhase.Opening || _state.value.phase == UvcPhase.Streaming
        WebcamLog.i("session.start ${target.describe()} phase=${_state.value.phase} busy=$busy")
        if (busy && device?.deviceName == target.deviceName) {
            WebcamLog.d("session.start ignored: already ${_state.value.phase} on this device")
            return
        }
        val h = helper ?: CameraHelper().also {
            it.setStateCallback(callback)
            helper = it
        }
        device = target
        _state.update {
            UvcSessionState(phase = UvcPhase.Opening, modelName = target.webcamModelName())
        }
        // Ask for USB access ourselves first, so the answer is logged and the library only
        // sees a device it is already allowed to open.
        ensureUsbPermission(target) {
            WebcamLog.i("selectDevice (usb permission held: ${usbManager.hasPermission(target)})")
            runCatching { h.selectDevice(target) }.onFailure { WebcamLog.e("selectDevice threw", it) }
        }
    }

    private var permissionReceiver: BroadcastReceiver? = null

    private fun ensureUsbPermission(target: UsbDevice, onGranted: () -> Unit) {
        if (usbManager.hasPermission(target)) {
            WebcamLog.i("USB permission already held")
            onGranted()
            return
        }
        clearPermissionReceiver()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                val held = usbManager.hasPermission(target)
                WebcamLog.i("USB permission answered: granted=$granted heldNow=$held extras=${intent.extras?.keySet()}")
                clearPermissionReceiver()
                probeAccess(target)
                if (granted || held) {
                    onGranted()
                } else {
                    _state.update { it.copy(phase = UvcPhase.PermissionDenied) }
                }
            }
        }
        permissionReceiver = receiver
        ContextCompat.registerReceiver(context, receiver, IntentFilter(PERMISSION_ACTION), ContextCompat.RECEIVER_NOT_EXPORTED)
        // The system fills in the answer, so the intent has to be mutable on Android 12 and up.
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        val reply = PendingIntent.getBroadcast(context, 0, Intent(PERMISSION_ACTION).setPackage(context.packageName), flags)
        WebcamLog.i("requesting USB permission for ${target.deviceName}")
        runCatching { usbManager.requestPermission(target, reply) }.onFailure {
            WebcamLog.e("requestPermission threw", it)
            clearPermissionReceiver()
            _state.update { s -> s.copy(phase = UvcPhase.Error, error = "USB access could not be requested.") }
        }
    }

    /** Diagnostics only: what Android says about this device right after the user answered. */
    private fun probeAccess(target: UsbDevice) {
        val granted = { p: String -> ContextCompat.checkSelfPermission(context, p) == android.content.pm.PackageManager.PERMISSION_GRANTED }
        WebcamLog.i("probe: CAMERA=${granted(android.Manifest.permission.CAMERA)} RECORD_AUDIO=${granted(android.Manifest.permission.RECORD_AUDIO)} sdk=${Build.VERSION.SDK_INT} rom=${Build.DISPLAY}")
        runCatching { usbManager.openDevice(target) }
            .onSuccess { c ->
                WebcamLog.i("probe: our own openDevice -> ${if (c == null) "null" else "opened (fd ${c.fileDescriptor})"}")
                c?.close()
            }
            .onFailure { WebcamLog.e("probe: our own openDevice threw", it) }
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            WebcamLog.i("probe: 500 ms later hasPermission=${usbManager.hasPermission(target)}")
        }, 500)
    }

    private fun clearPermissionReceiver() {
        permissionReceiver?.let { runCatching { context.unregisterReceiver(it) } }
        permissionReceiver = null
    }

    /** The camera this session is pointed at, for the raw bench. */
    fun currentDevice(): UsbDevice? = device

    fun attachSurface(target: Surface) {
        WebcamLog.d("attachSurface valid=${target.isValid} cameraOpen=$cameraOpen alreadyAdded=$surfaceAdded")
        if (surface === target && surfaceAdded) return
        surface = target
        surfaceAdded = false
        if (cameraOpen) addSurfaceNow()
    }

    fun detachSurface(target: Surface) {
        WebcamLog.d("detachSurface added=$surfaceAdded")
        if (surface !== target) return
        if (surfaceAdded) helper?.removeSurface(target)
        surface = null
        surfaceAdded = false
    }

    fun choose(option: UvcStreamOption) {
        WebcamLog.i("choose $option cameraOpen=$cameraOpen")
        chosen = option
        val h = helper ?: return
        if (!cameraOpen) return
        h.stopPreview()
        h.setPreviewSize(option.toSize(_state.value.options))
        h.startPreview()
        beginTracking()
        _state.update { it.copy(active = option, phase = UvcPhase.Streaming) }
    }

    /** Restart the stream without unplugging. Used when frames stop for a long time. */
    fun restartStream() {
        WebcamLog.i("restartStream cameraOpen=$cameraOpen")
        val h = helper ?: return
        if (!cameraOpen) {
            device?.let { h.selectDevice(it) }
            return
        }
        h.stopPreview()
        h.startPreview()
        beginTracking()
    }

    /** Close the stream but keep the device selected, e.g. when the app goes to the background. */
    fun pause() {
        WebcamLog.i("pause cameraOpen=$cameraOpen")
        surface?.let { if (surfaceAdded) helper?.removeSurface(it) }
        surfaceAdded = false
        helper?.closeCamera()
    }

    fun resume() {
        WebcamLog.i("resume device=${device?.deviceName} cameraOpen=$cameraOpen")
        if (device == null || cameraOpen) return
        _state.update { it.copy(phase = UvcPhase.Opening) }
        helper?.openCamera(openParam())
    }

    fun release() {
        WebcamLog.i("release")
        clearPermissionReceiver()
        helper?.release()
        helper = null
        device = null
        surface = null
        surfaceAdded = false
        cameraOpen = false
    }

    private fun addSurfaceNow() {
        val s = surface ?: run { WebcamLog.d("addSurfaceNow skipped: no surface yet"); return }
        if (!s.isValid) { WebcamLog.w("addSurfaceNow skipped: surface not valid"); return }
        helper?.addSurface(s, false)
        surfaceAdded = true
        WebcamLog.i("surface added to the camera")
    }

    private fun openParam(): UVCParam {
        // If the camera does not offer this exact size, the library falls back to its largest.
        val wanted = chosen ?: UvcStreamOption(
            UvcFrameFormat.Mjpeg,
            UvcStreamOptions.DEFAULT_WIDTH,
            UvcStreamOptions.DEFAULT_HEIGHT,
            UvcStreamOptions.DEFAULT_FPS,
        )
        return UVCParam(wanted.toSize(emptyList()), 0)
    }

    private fun readWireFormats(target: UsbDevice): List<UvcDescriptorFormat> = runCatching {
        // A second handle only to read the cached descriptors; no interface is claimed.
        val connection = usbManager.openDevice(target)
        if (connection == null) {
            WebcamLog.w("readWireFormats: openDevice returned null")
            return emptyList()
        }
        try {
            val raw = connection.rawDescriptors
            WebcamLog.d("descriptors: ${raw?.size ?: 0} bytes")
            raw?.let(UvcDescriptorParser::parse).orEmpty().also { WebcamLog.i("wire formats: $it") }
        } finally {
            connection.close()
        }
    }.onFailure { WebcamLog.e("readWireFormats failed", it) }.getOrDefault(emptyList())

    private val callback = object : ICameraHelper.StateCallback {
        override fun onAttach(attached: UsbDevice) {
            val current = device
            WebcamLog.i("onAttach ${attached.describe()} isFujiWebcam=${attached.isFujiWebcam()} current=${current?.deviceName}")
            if (attached.isFujiWebcam() && (current == null || _state.value.phase == UvcPhase.Detached)) {
                start(attached)
            }
        }

        override fun onDeviceOpen(opened: UsbDevice, isFirstOpen: Boolean) {
            WebcamLog.i("onDeviceOpen ${opened.deviceName} firstOpen=$isFirstOpen")
            if (opened.deviceName != device?.deviceName) {
                WebcamLog.w("onDeviceOpen for a different device than ${device?.deviceName}; ignored")
                return
            }
            val formats = readWireFormats(opened)
            _state.update { it.copy(wireFormats = formats) }
            val param = openParam()
            WebcamLog.i("openCamera with preview ${param.previewSize}")
            runCatching { helper?.openCamera(param) }.onFailure { WebcamLog.e("openCamera threw", it) }
        }

        override fun onCameraOpen(opened: UsbDevice) {
            val h = helper ?: return
            cameraOpen = true
            val sizes = h.supportedSizeList.orEmpty()
            val options = sizes.flatMap { it.toOptions() }
            WebcamLog.i("onCameraOpen: ${sizes.size} size entries, ${options.size} usable options")
            WebcamLog.i("offered: ${options.joinToString { "${it.format} ${it.width}x${it.height}@${it.fps}" }}")
            if (options.isEmpty()) {
                WebcamLog.w("onCameraOpen: no usable stream options; sizes were ${sizes.map { "type=${it.type} ${it.width}x${it.height}" }}")
                _state.update { it.copy(phase = UvcPhase.Unsupported, options = emptyList()) }
                return
            }
            val pick = chosen?.takeIf { it in options } ?: UvcStreamOptions.pickDefault(options)!!
            val current = h.previewSize
            WebcamLog.i("picked $pick; camera preview is ${current?.width}x${current?.height} type=${current?.type} fps=${current?.fps}")
            if (current == null || current.width != pick.width || current.height != pick.height ||
                current.type != pick.frameType() || current.fps != pick.fps
            ) {
                h.setPreviewSize(pick.toSize(options))
            }
            // Experiment: with the raw frame callback on, no picture reached the screen. Left off
            // while we find out whether the callback is what stalls the stream.
            if (COUNT_FRAMES) h.setFrameCallback(frameCallback, UVCCamera.PIXEL_FORMAT_RAW)
            WebcamLog.i("startPreview (surface ready: ${surface != null})")
            runCatching { h.startPreview() }.onFailure { WebcamLog.e("startPreview threw", it) }
            addSurfaceNow()
            beginTracking()
            _state.update {
                it.copy(phase = UvcPhase.Streaming, options = UvcStreamOptions.sorted(options), active = pick, error = null)
            }
        }

        override fun onCameraClose(closed: UsbDevice) {
            WebcamLog.i("onCameraClose ${closed.deviceName}")
            cameraOpen = false
            surfaceAdded = false
            _state.update { if (it.phase == UvcPhase.Streaming) it.copy(phase = UvcPhase.Idle) else it }
        }

        override fun onDeviceClose(closed: UsbDevice) {
            WebcamLog.i("onDeviceClose ${closed.deviceName}")
        }

        override fun onDetach(detached: UsbDevice) {
            WebcamLog.i("onDetach ${detached.deviceName} (ours: ${device?.deviceName})")
            if (detached.deviceName != device?.deviceName) return
            cameraOpen = false
            surfaceAdded = false
            _state.update { UvcSessionState(phase = UvcPhase.Detached) }
        }

        override fun onCancel(cancelled: UsbDevice) {
            WebcamLog.w("onCancel: the USB permission request was refused or dismissed for ${cancelled.deviceName}")
            _state.update { it.copy(phase = UvcPhase.PermissionDenied) }
        }

        // Replaces the library default, which shows a toast.
        override fun onError(failed: UsbDevice, e: CameraException) {
            val busy = e.code == CameraException.CAMERA_OPEN_ERROR_BUSY
            WebcamLog.e("onError code=${e.code} busy=$busy message=${e.message}", e)
            _state.update {
                it.copy(
                    phase = UvcPhase.Error,
                    error = if (busy) "The camera is busy. Unplug it and plug it back in." else (e.message ?: "The feed could not start."),
                )
            }
        }
    }
}

private fun UvcStreamOption.frameType(): Int = when (format) {
    UvcFrameFormat.Mjpeg -> UVCCamera.UVC_VS_FRAME_MJPEG
    UvcFrameFormat.Yuyv -> UVCCamera.UVC_VS_FRAME_UNCOMPRESSED
}

private fun UvcStreamOption.toSize(all: List<UvcStreamOption>): Size {
    val rates = all.filter { it.format == format && it.width == width && it.height == height }
        .map { it.fps }
        .ifEmpty { listOf(fps) }
    return Size(frameType(), width, height, fps, ArrayList(rates))
}

private fun Size.toOptions(): List<UvcStreamOption> {
    val format = when (type) {
        UVCCamera.UVC_VS_FRAME_MJPEG -> UvcFrameFormat.Mjpeg
        UVCCamera.UVC_VS_FRAME_UNCOMPRESSED -> UvcFrameFormat.Yuyv
        else -> return emptyList()
    }
    val rates = fpsList?.takeIf { it.isNotEmpty() } ?: listOf(fps)
    return rates.distinct().map { UvcStreamOption(format, width, height, it) }
}

private fun UsbDevice.describe(): String {
    val classes = (0 until interfaceCount).map { "0x%02X".format(getInterface(it).interfaceClass) }
    return "name=$deviceName vid=0x%04X pid=0x%04X product=$productName interfaceClasses=$classes".format(vendorId, productId)
}
