package com.ilfforever.fujisync.data.uvc

import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.SystemClock
import android.view.Surface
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

    private val frameCallback = IFrameCallback { tracker.onFrame(SystemClock.elapsedRealtime()) }

    fun start(target: UsbDevice) {
        val busy = _state.value.phase == UvcPhase.Opening || _state.value.phase == UvcPhase.Streaming
        if (busy && device?.deviceName == target.deviceName) return
        val h = helper ?: CameraHelper().also {
            it.setStateCallback(callback)
            helper = it
        }
        device = target
        _state.update {
            UvcSessionState(phase = UvcPhase.Opening, modelName = target.webcamModelName())
        }
        // Shows the system USB permission dialog when the app does not hold it yet.
        h.selectDevice(target)
    }

    fun attachSurface(target: Surface) {
        if (surface === target && surfaceAdded) return
        surface = target
        surfaceAdded = false
        if (cameraOpen) addSurfaceNow()
    }

    fun detachSurface(target: Surface) {
        if (surface !== target) return
        if (surfaceAdded) helper?.removeSurface(target)
        surface = null
        surfaceAdded = false
    }

    fun choose(option: UvcStreamOption) {
        chosen = option
        val h = helper ?: return
        if (!cameraOpen) return
        h.stopPreview()
        h.setPreviewSize(option.toSize(_state.value.options))
        h.startPreview()
        tracker.begin(SystemClock.elapsedRealtime())
        _state.update { it.copy(active = option, phase = UvcPhase.Streaming) }
    }

    /** Restart the stream without unplugging. Used when frames stop for a long time. */
    fun restartStream() {
        val h = helper ?: return
        if (!cameraOpen) {
            device?.let { h.selectDevice(it) }
            return
        }
        h.stopPreview()
        h.startPreview()
        tracker.begin(SystemClock.elapsedRealtime())
    }

    /** Close the stream but keep the device selected, e.g. when the app goes to the background. */
    fun pause() {
        surface?.let { if (surfaceAdded) helper?.removeSurface(it) }
        surfaceAdded = false
        helper?.closeCamera()
    }

    fun resume() {
        if (device == null || cameraOpen) return
        _state.update { it.copy(phase = UvcPhase.Opening) }
        helper?.openCamera(openParam())
    }

    fun release() {
        helper?.release()
        helper = null
        device = null
        surface = null
        surfaceAdded = false
        cameraOpen = false
    }

    private fun addSurfaceNow() {
        val s = surface ?: return
        if (!s.isValid) return
        helper?.addSurface(s, false)
        surfaceAdded = true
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
        val connection = usbManager.openDevice(target) ?: return emptyList()
        try {
            connection.rawDescriptors?.let(UvcDescriptorParser::parse).orEmpty()
        } finally {
            connection.close()
        }
    }.getOrDefault(emptyList())

    private val callback = object : ICameraHelper.StateCallback {
        override fun onAttach(attached: UsbDevice) {
            val current = device
            if (attached.isFujiWebcam() && (current == null || _state.value.phase == UvcPhase.Detached)) {
                start(attached)
            }
        }

        override fun onDeviceOpen(opened: UsbDevice, isFirstOpen: Boolean) {
            if (opened.deviceName != device?.deviceName) return
            val formats = readWireFormats(opened)
            _state.update { it.copy(wireFormats = formats) }
            helper?.openCamera(openParam())
        }

        override fun onCameraOpen(opened: UsbDevice) {
            val h = helper ?: return
            cameraOpen = true
            val options = h.supportedSizeList.orEmpty().flatMap { it.toOptions() }
            if (options.isEmpty()) {
                _state.update { it.copy(phase = UvcPhase.Unsupported, options = emptyList()) }
                return
            }
            val pick = chosen?.takeIf { it in options } ?: UvcStreamOptions.pickDefault(options)!!
            val current = h.previewSize
            if (current == null || current.width != pick.width || current.height != pick.height ||
                current.type != pick.frameType() || current.fps != pick.fps
            ) {
                h.setPreviewSize(pick.toSize(options))
            }
            h.setFrameCallback(frameCallback, UVCCamera.PIXEL_FORMAT_RAW)
            h.startPreview()
            addSurfaceNow()
            tracker.begin(SystemClock.elapsedRealtime())
            _state.update {
                it.copy(phase = UvcPhase.Streaming, options = UvcStreamOptions.sorted(options), active = pick, error = null)
            }
        }

        override fun onCameraClose(closed: UsbDevice) {
            cameraOpen = false
            surfaceAdded = false
            _state.update { if (it.phase == UvcPhase.Streaming) it.copy(phase = UvcPhase.Idle) else it }
        }

        override fun onDeviceClose(closed: UsbDevice) = Unit

        override fun onDetach(detached: UsbDevice) {
            if (detached.deviceName != device?.deviceName) return
            cameraOpen = false
            surfaceAdded = false
            _state.update { UvcSessionState(phase = UvcPhase.Detached) }
        }

        override fun onCancel(cancelled: UsbDevice) {
            _state.update { it.copy(phase = UvcPhase.PermissionDenied) }
        }

        // Replaces the library default, which shows a toast.
        override fun onError(failed: UsbDevice, e: CameraException) {
            val busy = e.code == CameraException.CAMERA_OPEN_ERROR_BUSY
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
