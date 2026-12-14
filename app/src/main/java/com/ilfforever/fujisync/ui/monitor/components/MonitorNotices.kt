package com.ilfforever.fujisync.ui.monitor.components

import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.ui.monitor.MonitorStage

/** The status panel text for every stage that has no picture. */
internal fun monitorNotice(stage: MonitorStage): MonitorNotice = when (stage) {
    MonitorStage.NeedsCameraPermission -> MonitorNotice(
        title = "Camera and microphone access needed",
        body = "The camera is in webcam mode, and Android only lets an app read a USB camera once camera access is allowed. This camera has a microphone, so Android asks for that too. FujiSync shows the picture and records nothing.",
        action = "Allow access",
    )
    MonitorStage.NoCamera -> MonitorNotice(
        title = "No camera plugged in",
        body = "Plug in a camera with its USB mode set to USB TETHER SHOOTING AUTO. Webcam mode works too, with the picture only. This page picks it up by itself.",
        action = "Check again",
    )
    is MonitorStage.WrongMode -> MonitorNotice(
        title = "${stage.model ?: "The camera"} is in ${modeName(stage.mode)}",
        body = wrongModeBody(stage.mode),
        model = stage.model,
        action = "Check again",
    )
    MonitorStage.UsbPermissionDenied -> MonitorNotice(
        title = "USB access was not allowed",
        body = "Android asks for permission each time the camera is plugged in.",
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
        title = "Live view could not start",
        body = stage.message,
        action = "Try again",
    )
    MonitorStage.Opening, MonitorStage.Streaming -> MonitorNotice(title = "", body = "")
}

private fun wrongModeBody(mode: CameraUsbMode): String = when (mode) {
    CameraUsbMode.Ptp -> "That mode reads recipes only. Set USB mode to USB TETHER SHOOTING AUTO for live view, and switch back to read recipes."
    else -> "Set its USB mode to USB TETHER SHOOTING AUTO for live view, or to webcam for the picture only."
}

private fun modeName(mode: CameraUsbMode): String = when (mode) {
    CameraUsbMode.Ptp -> "RAW CONV. mode"
    CameraUsbMode.CardReader -> "card reader mode"
    else -> "a mode that sends no picture"
}
