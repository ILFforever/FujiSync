package com.ilfforever.fujisync.ui.monitor.components

import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.ui.monitor.MonitorStage

/** The notice text for every stage that has no picture. */
internal fun monitorNotice(stage: MonitorStage): MonitorNotice = when (stage) {
    MonitorStage.NeedsCameraPermission -> MonitorNotice(
        title = "Camera and microphone access needed",
        body = "Android only lets an app read a USB camera once camera access is allowed. This camera has a microphone, so Android asks for that too. FujiSync shows the picture and records nothing.",
        action = "Allow access",
    )
    MonitorStage.NoCamera -> MonitorNotice(
        title = "Waiting for a camera",
        body = "Plug in a camera with its USB mode set to webcam. This page picks it up on its own.",
    )
    is MonitorStage.WrongMode -> MonitorNotice(
        title = "The camera is not in webcam mode",
        body = when (stage.mode) {
            CameraUsbMode.Ptp -> "It is connected for recipes right now (USB RAW CONV. / Backup Restore). Switch its USB mode to webcam to see the picture."
            CameraUsbMode.CardReader -> "It is connected as a card reader right now. Switch its USB mode to webcam to see the picture."
            else -> "It is connected in a mode that sends no picture. Switch its USB mode to webcam."
        },
    )
    MonitorStage.UsbPermissionDenied -> MonitorNotice(
        title = "USB access was not allowed",
        body = "Android needs your permission each time the camera is plugged in.",
        action = "Try again",
    )
    is MonitorStage.Unsupported -> MonitorNotice(
        title = "This picture format is not supported yet",
        body = "The camera sends video that FujiSync can't draw. It shows MJPEG and YUYV only. What the camera offers:",
        detail = stage.wireFormats.map { format ->
            val sizes = format.sizes.joinToString(" and ") { (w, h) -> "$w × $h" }
            if (sizes.isEmpty()) format.label else "${format.label}: $sizes"
        }.ifEmpty { listOf("No video formats could be read.") },
        action = "Try again",
    )
    is MonitorStage.Failed -> MonitorNotice(
        title = "The feed could not start",
        body = stage.message,
        action = "Try again",
    )
    MonitorStage.Opening, MonitorStage.Streaming -> MonitorNotice(title = "", body = "")
}
