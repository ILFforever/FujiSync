package com.ilfforever.fujisync.ui.camera

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.ilfforever.fujisync.data.usb.CameraSessionManager
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.domain.repository.CameraRepository
import com.ilfforever.fujisync.ui.CameraUiState
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotWriterTest {
    private val sessions: CameraSessionManager = mockk()
    private val usb: UsbManager = mockk { every { hasPermission(any<UsbDevice>()) } returns true }
    private val context: Context = mockk {
        every { getString(any()) } returns "message"
        every { getString(any(), *anyVararg()) } returns "message"
    }
    private val repository: CameraRepository = mockk {
        every { scanUsb() } returns listOf(mockk { every { mode } returns CameraUsbMode.Ptp; every { device } returns mockk() })
    }
    private val camera = MutableStateFlow(CameraUiState(connected = true, cameraModel = "X-H2"))
    private val busy = MutableStateFlow(false)
    private val recipe = RecipeUiModel(slot = "", name = "Leica-Like", sim = "Provia", pills = emptyList(), libraryId = "a")
    private val refused = SlotWriteStage.Refused(listOf(RefusedSetting("Dynamic Range", "DR400%")))

    private fun TestScope.writer() = SlotWriter(context, usb, repository, sessions, this, camera, busy) {}

    private fun answer(vararg stages: SlotWriteStage) {
        coEvery { sessions.withSession<SlotWriteReport>(any(), any(), any(), any()) } returnsMany
            stages.map { Result.success(SlotWriteReport(recipe.copy(slot = "C1"), it)) }
    }

    @Test
    fun goodWrite_showsTheResult_thenClearsItself() = runTest {
        answer(SlotWriteStage.Written)
        val writer = writer()
        writer.start(recipe, "C1")
        assertEquals(SlotWriteStage.Writing, writer.write.value?.stage)
        runCurrent()
        assertEquals(SlotWriteStage.Written, writer.write.value?.stage)
        assertEquals("C1", camera.value.slots.single().slot)
        advanceUntilIdle()
        assertNull(writer.write.value)
    }

    @Test
    fun refusal_staysUntilDismissed() = runTest {
        answer(refused)
        val writer = writer()
        writer.start(recipe, "C1")
        advanceUntilIdle()
        assertEquals(refused, writer.write.value?.stage)
        assertFalse(busy.value)
        writer.dismiss()
        assertNull(writer.write.value)
    }

    @Test
    fun retry_writesTheSameRecipeToTheSameSlot() = runTest {
        answer(refused, SlotWriteStage.Written)
        val writer = writer()
        writer.start(recipe, "C1")
        advanceUntilIdle()
        writer.retry()
        runCurrent()
        assertEquals(SlotWriteState("C1", recipe, SlotWriteStage.Written), writer.write.value)
    }

    @Test
    fun closingThePageMidWrite_keepsTheResultComing() = runTest {
        val gate = CompletableDeferred<Unit>()
        coEvery { sessions.withSession<SlotWriteReport>(any(), any(), any(), any()) } coAnswers {
            gate.await()
            Result.success(SlotWriteReport(null, refused))
        }
        val writer = writer()
        writer.start(recipe, "C1")
        runCurrent()
        writer.dismiss()
        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(refused, writer.write.value?.stage)
    }

    @Test
    fun unpluggedCamera_isReported() = runTest {
        camera.value = CameraUiState(connected = false)
        val writer = writer()
        writer.start(recipe, "C1")
        assertTrue(writer.write.value?.stage is SlotWriteStage.Failed)
    }

    @Test
    fun result_belongsToThePageItStartedOn() {
        val write = SlotWriteState("C1", recipe)
        assertTrue(write.isFrom(recipe))
        assertFalse(write.isFrom(recipe.copy(libraryId = "b")))
        assertFalse(write.isFrom(null))
    }
}
