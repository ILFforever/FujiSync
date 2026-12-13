package com.ilfforever.fujisync.ui.monitor

import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.uvc.FeedStats
import com.ilfforever.fujisync.data.uvc.UvcDescriptorFormat
import com.ilfforever.fujisync.data.uvc.UvcStreamOption

/** What the Monitor page shows. One stage at a time, so the page is honest about where it is. */
sealed interface MonitorStage {
    /** Android needs camera access before it will hand a USB video device to an app. */
    data object NeedsCameraPermission : MonitorStage

    /** No Fujifilm body on the cable. */
    data object NoCamera : MonitorStage

    /** A Fujifilm body is plugged in, but its USB mode is not webcam. */
    data class WrongMode(val mode: CameraUsbMode, val model: String? = null) : MonitorStage

    /** Webcam found; asking for USB access or opening the stream. */
    data object Opening : MonitorStage

    data object UsbPermissionDenied : MonitorStage

    /** The camera only offers formats the UVC library cannot draw. */
    data class Unsupported(val wireFormats: List<UvcDescriptorFormat>) : MonitorStage

    data class Failed(val message: String) : MonitorStage

    /** The stream is open. [stats] says whether frames are arriving. */
    data object Streaming : MonitorStage
}

data class MonitorUiState(
    val stage: MonitorStage = MonitorStage.NoCamera,
    val modelName: String? = null,
    val options: List<UvcStreamOption> = emptyList(),
    val active: UvcStreamOption? = null,
    val wireFormats: List<UvcDescriptorFormat> = emptyList(),
    val stats: FeedStats? = null,
)
