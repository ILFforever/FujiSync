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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test
    fun refusedDr400_saysWhichIsoItNeeds() = runTest {
        coEvery { camera.writePreset(any()) } returns FujiRecipeCamera.WriteResult(16, 1, 0, listOf(refusedRange(400)))
        coEvery { camera.readPreset(CameraSlot.C1) } returns preset(dynamicRange = 100)
        val stage = camera.writeAndReport(CameraSlot.C1, recipe).result as SlotWriteStage.Refused
        assertTrue(stage.advice!!.startsWith("DR400% usually needs ISO 640"))
    }

    @Test
    fun lostConnection_doesNotBlameTheIso() = runTest {
        coEvery { camera.writePreset(any()) } returns FujiRecipeCamera.WriteResult(16, 1, 0, listOf(refusedRange(400)))
        coEvery { camera.readPreset(CameraSlot.C1) } throws IllegalStateException("gone")
        val stage = camera.writeAndReport(CameraSlot.C1, recipe).result as SlotWriteStage.Refused
        assertNull(stage.advice)
    }

    @Test
    fun isoAdvice_onlyForValuesWithAMinimum() {
        assertTrue(isoAdvice(listOf(refusedRange(200)))!!.contains("ISO 320"))
        assertNull(isoAdvice(listOf(refusedRange(100))))
        assertNull(isoAdvice(listOf(refusedRange(65535))))
        val strong = PropertyWriteOutcome(FujiPropertyCode.DRangePriority, "D Range Priority", 2, WriteStatus.Failed)
        assertTrue(isoAdvice(listOf(strong))!!.startsWith("D Range Priority Strong usually needs ISO 640"))
    }

    private fun refusedRange(value: Int) =
        PropertyWriteOutcome(FujiPropertyCode.DynamicRange, "Dynamic Range", value, WriteStatus.Failed, responseCode = 0x201C)

    private fun preset(dynamicRange: Int) = RecipePreset(
        slot = CameraSlot.C1,
        name = "Test",
        properties = mapOf(FujiPropertyCode.FilmSimulation to 1, FujiPropertyCode.DynamicRange to dynamicRange),
    )
}
