package com.ilfforever.fujisync.ui.shots.components

import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.ui.shots.ShotsStage

/** Where things stand, and the one action that moves it on, if any. */
internal data class ShotsNotice(
    val title: String,
    val body: String,
    val model: String? = null,
    val action: String? = null,
)

/** The status panel text for every stage before shots can come in. */
internal fun shotsNotice(stage: ShotsStage): ShotsNotice = when (stage) {
    ShotsStage.NoCamera -> ShotsNotice(
        title = "No camera plugged in",
        body = "Plug in a camera with its USB mode set to USB TETHER SHOOTING AUTO. This page picks it up by itself.",
        action = "Check again",
    )
    is ShotsStage.WrongMode -> ShotsNotice(
        title = "${stage.model ?: "The camera"} is in ${modeName(stage.mode)}",
        body = "Set its USB mode to USB TETHER SHOOTING AUTO to send each shot to the phone, and switch back to read recipes.",
        model = stage.model,
        action = "Check again",
    )
    ShotsStage.UsbPermissionDenied -> ShotsNotice(
        title = "USB access was not allowed",
        body = "Android asks for permission each time the camera is plugged in.",
        action = "Try again",
    )
    ShotsStage.Opening -> ShotsNotice(
        title = "Connecting to the camera",
        body = "Opening a USB session and reading which files the camera already holds. Those stay on the camera.",
    )
    is ShotsStage.Failed -> ShotsNotice(
        title = "Shots could not come in",
        body = stage.message,
        action = "Try again",
    )
    ShotsStage.Watching -> ShotsNotice(title = "", body = "")
}

private fun modeName(mode: CameraUsbMode): String = when (mode) {
    CameraUsbMode.Ptp -> "RAW CONV. mode"
    CameraUsbMode.CardReader -> "card reader mode"
    CameraUsbMode.Webcam -> "webcam mode"
    else -> "a mode that sends no files"
}
