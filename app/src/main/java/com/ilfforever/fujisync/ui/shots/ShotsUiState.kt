package com.ilfforever.fujisync.ui.shots

import com.ilfforever.fujisync.data.tether.IncomingShot
import com.ilfforever.fujisync.data.tether.ShotStatus
import com.ilfforever.fujisync.data.tether.ShotWatchPhase
import com.ilfforever.fujisync.data.tether.TetherShotState
import com.ilfforever.fujisync.data.usb.CameraUsbMode

/** Where the Tether shots page stands. One stage at a time, so it never claims more than is true. */
sealed interface ShotsStage {
    data object NoCamera : ShotsStage

    /** A Fujifilm body is plugged in, but in a USB mode that offers no tether shooting. */
    data class WrongMode(val mode: CameraUsbMode, val model: String?) : ShotsStage

    data object UsbPermissionDenied : ShotsStage

    /** Asking for USB access, or opening the session. */
    data object Opening : ShotsStage

    /** Connected in tether mode and waiting for the next shot. */
    data object Watching : ShotsStage

    data class Failed(val message: String) : ShotsStage
}

data class ShotsUiState(
    val stage: ShotsStage = ShotsStage.NoCamera,
    val modelName: String? = null,
    /** Newest first. Kept after the camera is unplugged, until the page closes. */
    val shots: List<IncomingShot> = emptyList(),
) {
    val receiving: Boolean get() = shots.any { it.status == ShotStatus.Receiving }
}

/** What the scan and the session say, in one place, so the stage is worked out the same way every time. */
internal data class ShotsInputs(
    val scannedMode: CameraUsbMode,
    val scannedModel: String?,
    val usbPermissionDenied: Boolean,
    val session: TetherShotState,
)

internal fun shotsStage(inputs: ShotsInputs): ShotsStage {
    val session = inputs.session
    return when {
        inputs.scannedMode == CameraUsbMode.NotPlugged -> ShotsStage.NoCamera
        inputs.scannedMode != CameraUsbMode.Ptp -> ShotsStage.WrongMode(inputs.scannedMode, inputs.scannedModel)
        inputs.usbPermissionDenied -> ShotsStage.UsbPermissionDenied
        session.phase == ShotWatchPhase.Watching -> ShotsStage.Watching
        session.phase == ShotWatchPhase.NotTetherMode ->
            ShotsStage.WrongMode(CameraUsbMode.Ptp, session.modelName ?: inputs.scannedModel)
        session.phase == ShotWatchPhase.Error ->
            ShotsStage.Failed(session.error ?: "The camera stopped answering over USB.")
        else -> ShotsStage.Opening
    }
}
