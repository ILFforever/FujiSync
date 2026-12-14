package com.ilfforever.fujisync.ui.monitor

import com.ilfforever.fujisync.data.tether.TetherPhase
import com.ilfforever.fujisync.data.tether.TetherSessionState
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.uvc.UvcSessionState
import org.junit.Assert.assertEquals
import org.junit.Test

class MonitorStageMapperTest {

    private fun inputs(
        source: MonitorSource? = null,
        mode: CameraUsbMode = CameraUsbMode.NotPlugged,
        tether: TetherSessionState = TetherSessionState(),
        cameraPermission: Boolean = true,
    ) = MonitorInputs(
        source = source,
        scannedMode = mode,
        scannedModel = "X-H2",
        hasCameraPermission = cameraPermission,
        usbPermissionDenied = false,
        uvc = UvcSessionState(),
        tether = tether,
    )

    @Test
    fun nothingPluggedIn() {
        assertEquals(MonitorStage.NoCamera, monitorStage(inputs()))
    }

    @Test
    fun ptpBodyWaitingForUsbAccessIsOpening() {
        assertEquals(MonitorStage.Opening, monitorStage(inputs(mode = CameraUsbMode.Ptp)))
    }

    @Test
    fun tetherStreaming() {
        val state = TetherSessionState(phase = TetherPhase.Streaming)
        assertEquals(MonitorStage.Streaming, monitorStage(inputs(MonitorSource.Tether, CameraUsbMode.Ptp, state)))
    }

    @Test
    fun ptpWithoutLiveViewIsRawConvMode() {
        val state = TetherSessionState(phase = TetherPhase.NotTetherMode, modelName = "X-H2")
        assertEquals(
            MonitorStage.WrongMode(CameraUsbMode.Ptp, "X-H2"),
            monitorStage(inputs(MonitorSource.Tether, CameraUsbMode.Ptp, state)),
        )
    }

    @Test
    fun cameraPermissionOnlyMattersForWebcam() {
        assertEquals(MonitorStage.Opening, monitorStage(inputs(mode = CameraUsbMode.Ptp, cameraPermission = false)))
        assertEquals(
            MonitorStage.NeedsCameraPermission,
            monitorStage(inputs(mode = CameraUsbMode.Webcam, cameraPermission = false)),
        )
    }
}
