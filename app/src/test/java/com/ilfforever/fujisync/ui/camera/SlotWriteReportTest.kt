package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.data.usb.FujiRecipeCamera
import com.ilfforever.fujisync.data.usb.PropertyWriteOutcome
import com.ilfforever.fujisync.data.usb.WriteStatus
import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.domain.model.FujiPropertyCode
import com.ilfforever.fujisync.domain.model.RecipePreset
import com.ilfforever.fujisync.ui.model.toUiModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SlotWriteReportTest {
    private val camera: FujiRecipeCamera = mockk()
    private val recipe = preset(dynamicRange = 65535).toUiModel()

    @Test
    fun cleanWrite_reportsNoProblem_andDoesNotReadBack() = runTest {
        coEvery { camera.writePreset(any()) } returns FujiRecipeCamera.WriteResult(17, 0, 0)
        val report = camera.writeAndReport(CameraSlot.C2, recipe)
        assertEquals(SlotWriteStage.Written, report.result)
        assertEquals("C2", report.inSlot?.slot)
        coVerify(exactly = 0) { camera.readPreset(any()) }
    }

    @Test
    fun refusedSetting_isNamed_andTheSlotShowsWhatTheCameraHas() = runTest {
        val refused = PropertyWriteOutcome(FujiPropertyCode.DynamicRange, "Dynamic Range", 0, WriteStatus.Failed, responseCode = 0x201C)
        coEvery { camera.writePreset(any()) } returns FujiRecipeCamera.WriteResult(16, 1, 0, listOf(refused))
        coEvery { camera.readPreset(CameraSlot.C1) } returns preset(dynamicRange = 400)
        val report = camera.writeAndReport(CameraSlot.C1, recipe)
        assertEquals(SlotWriteStage.Refused(listOf(RefusedSetting("Dynamic Range", "DR400%"))), report.result)
        assertEquals("DR400%", report.inSlot?.effects?.get("Dynamic Range"))
    }

    private fun preset(dynamicRange: Int) = RecipePreset(
        slot = CameraSlot.C1,
        name = "Test",
        properties = mapOf(FujiPropertyCode.FilmSimulation to 1, FujiPropertyCode.DynamicRange to dynamicRange),
    )
}
