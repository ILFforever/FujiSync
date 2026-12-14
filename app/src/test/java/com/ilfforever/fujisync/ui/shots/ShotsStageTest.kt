package com.ilfforever.fujisync.ui.shots

import com.ilfforever.fujisync.data.tether.ShotWatchPhase
import com.ilfforever.fujisync.data.tether.TetherShotState
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ShotsStageTest {

    private fun stage(
        mode: CameraUsbMode = CameraUsbMode.Ptp,
        denied: Boolean = false,
        phase: ShotWatchPhase = ShotWatchPhase.Idle,
        error: String? = null,
    ) = shotsStage(ShotsInputs(mode, "X-H2", denied, TetherShotState(phase = phase, error = error)))

    @Test
    fun unplugged() = assertEquals(ShotsStage.NoCamera, stage(mode = CameraUsbMode.NotPlugged))

    @Test
    fun cardReaderMode() =
        assertEquals(ShotsStage.WrongMode(CameraUsbMode.CardReader, "X-H2"), stage(mode = CameraUsbMode.CardReader))

    @Test
    fun rawConvModeSaysSoOnceTheSessionKnows() =
        assertEquals(ShotsStage.WrongMode(CameraUsbMode.Ptp, "X-H2"), stage(phase = ShotWatchPhase.NotTetherMode))

    @Test
    fun usbAccessRefused() = assertEquals(ShotsStage.UsbPermissionDenied, stage(denied = true))

    @Test
    fun openingUntilTheSessionIsUp() = assertEquals(ShotsStage.Opening, stage(phase = ShotWatchPhase.Opening))

    @Test
    fun watching() = assertEquals(ShotsStage.Watching, stage(phase = ShotWatchPhase.Watching))

    @Test
    fun errorCarriesItsMessage() =
        assertEquals(ShotsStage.Failed("Camera gone."), stage(phase = ShotWatchPhase.Error, error = "Camera gone."))
}
