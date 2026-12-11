package com.ilfforever.fujisync.ui.detail

import com.ilfforever.fujisync.ui.model.RecipeUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotReplacementTest {

    private fun recipe(name: String, sim: String = "Classic Chrome", slot: String = "") =
        RecipeUiModel(slot = slot, name = name, sim = sim, pills = emptyList())

    private val incoming = recipe("Kodachrome 64")

    @Test
    fun `names both recipes and the slot`() {
        val r = slotReplacement("C3", incoming, recipe("Reala Street", sim = "Reala Ace", slot = "C3"))
        assertEquals("\"Kodachrome 64\" will replace \"Reala Street\" (Reala Ace) in C3.", r.confirmText())
        assertFalse(r.sameName)
    }

    @Test
    fun `slot label used as a fallback name counts as unnamed`() {
        val r = slotReplacement("C5", incoming, recipe("C5", sim = "Provia / Standard", slot = "C5"))
        assertNull(r.currentName)
        assertEquals("\"Kodachrome 64\" will replace the unnamed recipe (Provia / Standard) in C5.", r.confirmText())
    }

    @Test
    fun `same name reads as replacing the recipe of the same name`() {
        val r = slotReplacement("C2", incoming, recipe("kodachrome 64", slot = "C2"))
        assertTrue(r.sameName)
        assertEquals("\"Kodachrome 64\" will replace the recipe of the same name (Classic Chrome) in C2.", r.confirmText())
    }

    @Test
    fun `slot not read yet says only where it goes`() {
        val r = slotReplacement("C1", incoming, null)
        assertFalse(r.slotRead)
        assertEquals("\"Kodachrome 64\" will be written to C1.", r.confirmText())
    }

    @Test
    fun `blank incoming name gets a placeholder`() {
        val r = slotReplacement("C1", recipe("  "), null)
        assertEquals("Untitled recipe", r.incomingName)
    }

    @Test
    fun `blank sim is left out`() {
        val r = slotReplacement("C4", incoming, recipe("Acros Night", sim = " ", slot = "C4"))
        assertEquals("\"Kodachrome 64\" will replace \"Acros Night\" in C4.", r.confirmText())
    }
}
