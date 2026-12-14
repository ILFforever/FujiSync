package com.ilfforever.fujisync.domain.model

import com.ilfforever.fujisync.ui.camera.fitToCamera
import com.ilfforever.fujisync.ui.camera.slotsLeftAlone
import com.ilfforever.fujisync.ui.camera.slotsNotOn
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import org.junit.Assert.assertEquals
import org.junit.Test

class CustomSlotCountTest {

    @Test
    fun `four-slot bodies get C1 to C4`() {
        listOf("X-M5", "XM5", "X-S20", "X-S10").forEach { model ->
            assertEquals(model, 4, customSlotCount(model))
            assertEquals(model, listOf(CameraSlot.C1, CameraSlot.C2, CameraSlot.C3, CameraSlot.C4), customSlotsFor(model))
        }
    }

    @Test
    fun `other and unknown bodies keep seven`() {
        listOf("X-H2", "X-T5", "X-T50", "X-E5", "X100VI", "X-T30 III", "", "Fujifilm").forEach { model ->
            assertEquals(model, 7, customSlotCount(model))
        }
    }

    @Test
    fun `range label follows the count`() {
        assertEquals("C1–C4", slotRangeLabel(4))
        assertEquals("C1–C7", slotRangeLabel(7))
        assertEquals("C1-C4", slotRangeLabel(4, separator = "-"))
    }

    @Test
    fun `seven-slot set on an X-M5 writes C1 to C4 only`() {
        val set = recipes(7)
        val fit = set.fitToCamera(customSlotsFor("X-M5"))
        assertEquals(listOf("C1", "C2", "C3", "C4"), fit.map { it.slot })
        assertEquals(listOf("C5", "C6", "C7"), set.slotsNotOn(customSlotsFor("X-M5")))
    }

    @Test
    fun `four-slot set on a seven-slot body leaves C5 to C7 alone`() {
        val set = recipes(4)
        val fit = set.fitToCamera(customSlotsFor("X-H2"))
        assertEquals(listOf("C1", "C2", "C3", "C4"), fit.map { it.slot })
        assertEquals(listOf("C5", "C6", "C7"), set.slotsLeftAlone(customSlotsFor("X-H2")))
    }

    private fun recipes(count: Int) = CameraSlot.entries.take(count).map {
        RecipeUiModel(slot = it.label, name = "R${it.label}", sim = "Provia", pills = emptyList())
    }
}
