package com.ilfforever.fujisync.ui.monitor

import com.ilfforever.fujisync.data.tether.TetherPhase
import com.ilfforever.fujisync.data.tether.TetherSessionState
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.uvc.UvcPhase
import com.ilfforever.fujisync.data.uvc.UvcSessionState

/** Everything the stage depends on, gathered so the choice is one pure function. */
internal data class MonitorInputs(
    val source: MonitorSource?,
    val scannedMode: CameraUsbMode,
    val scannedModel: String?,
    val hasCameraPermission: Boolean,
    val usbPermissionDenied: Boolean,
    val uvc: UvcSessionState,
    val tether: TetherSessionState,
)

internal fun monitorStage(input: MonitorInputs): MonitorStage = when (input.source) {
    MonitorSource.Tether -> tetherStage(input)
    MonitorSource.Webcam -> webcamStage(input)
    null -> when {
        input.usbPermissionDenied -> MonitorStage.UsbPermissionDenied
        input.scannedMode == CameraUsbMode.Webcam && !input.hasCameraPermission -> MonitorStage.NeedsCameraPermission
        input.scannedMode == CameraUsbMode.Webcam || input.scannedMode == CameraUsbMode.Ptp -> MonitorStage.Opening
        input.scannedMode == CameraUsbMode.CardReader || input.scannedMode == CameraUsbMode.Other ->
            MonitorStage.WrongMode(input.scannedMode, input.scannedModel)
        else -> MonitorStage.NoCamera
    }
}

private fun tetherStage(input: MonitorInputs): MonitorStage {
    val t = input.tether
    return when (t.phase) {
        TetherPhase.Idle, TetherPhase.Opening -> MonitorStage.Opening
        TetherPhase.Streaming -> MonitorStage.Streaming
        // PTP but no live view: the body is in RAW CONV. mode, which reads recipes only.
        TetherPhase.NotTetherMode -> MonitorStage.WrongMode(CameraUsbMode.Ptp, t.modelName ?: input.scannedModel)
        TetherPhase.Refused, TetherPhase.Error -> MonitorStage.Failed(t.error ?: "Live view could not start.")
    }
}

private fun webcamStage(input: MonitorInputs): MonitorStage {
    val s = input.uvc
    return when {
        !input.hasCameraPermission -> MonitorStage.NeedsCameraPermission
        s.phase == UvcPhase.Streaming -> MonitorStage.Streaming
        s.phase == UvcPhase.Opening -> MonitorStage.Opening
        s.phase == UvcPhase.Unsupported -> MonitorStage.Unsupported(s.wireFormats)
        s.phase == UvcPhase.PermissionDenied -> MonitorStage.UsbPermissionDenied
        s.phase == UvcPhase.Error -> MonitorStage.Failed(s.error ?: "The feed could not start.")
        else -> MonitorStage.Opening
    }
}
