package com.ilfforever.fujisync.ui.monitor

import com.ilfforever.fujisync.data.tether.TetherExposurePickerState
import com.ilfforever.fujisync.data.tether.TetherLiveViewSettings
import com.ilfforever.fujisync.data.tether.TetherReadouts
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.uvc.FeedStats
import com.ilfforever.fujisync.data.uvc.UvcDescriptorFormat
import com.ilfforever.fujisync.data.uvc.UvcStreamOption

/** Where the picture comes from. Tether is the main path; webcam is the fallback. */
enum class MonitorSource {
    /** USB TETHER SHOOTING AUTO: live view over PTP, with readouts. */
    Tether,

    /** USB webcam mode: a UVC video stream, picture only. */
    Webcam,
}

/** What the Monitor page shows. One stage at a time, so the page is honest about where it is. */
sealed interface MonitorStage {
    /** Android needs camera access before it will hand a USB video device to an app (webcam only). */
    data object NeedsCameraPermission : MonitorStage

    /** No Fujifilm body on the cable. */
    data object NoCamera : MonitorStage

    /** A Fujifilm body is plugged in, but in a USB mode that sends no picture. */
    data class WrongMode(val mode: CameraUsbMode, val model: String? = null) : MonitorStage

    /** Camera found; asking for USB access or starting the picture. */
    data object Opening : MonitorStage

    data object UsbPermissionDenied : MonitorStage

    /** The camera only offers webcam formats the UVC library cannot draw. */
    data class Unsupported(val wireFormats: List<UvcDescriptorFormat>) : MonitorStage

    data class Failed(val message: String) : MonitorStage

    /** The picture is running. [MonitorUiState.stats] says whether frames are arriving. */
    data object Streaming : MonitorStage
}

data class MonitorUiState(
    val stage: MonitorStage = MonitorStage.NoCamera,
    val source: MonitorSource? = null,
    val modelName: String? = null,
    val options: List<UvcStreamOption> = emptyList(),
    val active: UvcStreamOption? = null,
    val wireFormats: List<UvcDescriptorFormat> = emptyList(),
    val stats: FeedStats? = null,
    val readouts: TetherReadouts = TetherReadouts(),
    /** Tether only: the live view frame's size in pixels, once the first frame is in. */
    val frameSize: Pair<Int, Int>? = null,
    val liveViewSettings: TetherLiveViewSettings = TetherLiveViewSettings(),
    val exposurePicker: TetherExposurePickerState? = null,
    val actionStatus: String? = null,
) {
    /** Width over height of the picture, for sizing the viewport. */
    val aspectRatio: Float
        get() = when (source) {
            MonitorSource.Tether -> frameSize?.let { (w, h) -> w.toFloat() / h } ?: (3f / 2f)
            else -> active?.let { it.width.toFloat() / it.height } ?: (16f / 9f)
        }
}
