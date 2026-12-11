package com.ilfforever.fujisync.ui.compare

import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.domain.model.FujiPropertyCode
import com.ilfforever.fujisync.domain.model.RecipePreset
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.toUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotSetDiffTest {

    private fun slot(slot: CameraSlot, highlight: Int = 0, name: String = "Recipe ${slot.label}"): RecipeUiModel =
        RecipePreset(
            slot = slot,
            name = name,
            properties = mapOf(
                FujiPropertyCode.FilmSimulation to 1,
                FujiPropertyCode.HighlightTone to highlight,
            ),
        ).toUiModel()

    private val camera = CameraSlot.entries.map { slot(it) }

    @Test
    fun `backup equal to the camera is on camera now`() {
        val diff = diffSlotSets(camera, camera)
        assertEquals(7, diff.slots.size)
        assertTrue(diff.matchesCamera)
        assertEquals("ON CAMERA NOW", diff.summaryLabel())
    }

    @Test
    fun `differing slots are listed and counted`() {
        val backup = camera.map {
            when (it.slot) {
                "C2" -> slot(CameraSlot.C2, highlight = 10)
                "C5" -> slot(CameraSlot.C5, name = "Renamed")
                else -> it
            }
        }
        val diff = diffSlotSets(camera, backup)
        assertEquals(listOf("C2", "C5"), diff.differingSlots.map { it.slot })
        assertEquals("2 SLOTS DIFFER", diff.summaryLabel())
        assertEquals(1, diff.forSlot("C2")?.diff?.settingsChanged)
        assertTrue(diff.forSlot("C5")?.diff?.nameChanged == true)
        assertFalse(diff.forSlot("C1")!!.differs)
    }

    @Test
    fun `slots the backup does not carry are left out`() {
        val partial = camera.filter { it.slot in setOf("C1", "C3") }
        val diff = diffSlotSets(camera, partial)
        assertEquals(listOf("C1", "C3"), diff.slots.map { it.slot })
        assertNull(diff.forSlot("C2"))
    }

    @Test
    fun `slots not yet read from the camera count as differing`() {
        val diff = diffSlotSets(camera = emptyList(), target = camera.take(1))
        assertEquals("1 SLOT DIFFERS", diff.summaryLabel())
        assertTrue(diff.slots.single().diff.currentMissing)
    }

    @Test
    fun `empty backup has nothing to compare`() {
        val diff = diffSlotSets(camera, emptyList())
        assertFalse(diff.matchesCamera)
        assertEquals("NO SLOTS", diff.summaryLabel())
    }
}
