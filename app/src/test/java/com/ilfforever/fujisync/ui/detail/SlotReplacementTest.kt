package com.ilfforever.fujisync.ui.detail

import com.ilfforever.fujisync.ui.model.RecipeUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class SlotReplacementTest {

    private fun recipe(name: String, sim: String = "Classic Chrome", slot: String = "") =
        RecipeUiModel(slot = slot, name = name, sim = sim, pills = emptyList())

    private val incoming = recipe("Tidewash Neg")

    @Test
    fun `names both recipes and the slot`() {
        val r = slotReplacement("C4", incoming, recipe("Fujicolor Superia", slot = "C4"))
        assertEquals("Tidewash Neg will replace Fujicolor Superia in C4.", r.text())
    }

    @Test
    fun `only the two recipe names are marked as names`() {
        val r = slotReplacement("C4", incoming, recipe("Fujicolor Superia", slot = "C4"))
        assertEquals(listOf("Tidewash Neg", "Fujicolor Superia"), r.segments().filter { it.isName }.map { it.text })
    }

    @Test
    fun `slot label used as a fallback name counts as unnamed`() {
        val r = slotReplacement("C5", incoming, recipe("C5", slot = "C5"))
        assertNull(r.currentName)
        assertEquals("Tidewash Neg will replace the unnamed recipe in C5.", r.text())
    }

    @Test
    fun `slot not read yet says only where it goes`() {
        val r = slotReplacement("C1", incoming, null)
        assertFalse(r.slotRead)
        assertEquals("Tidewash Neg will go into C1.", r.text())
    }

    @Test
    fun `blank incoming name gets a placeholder`() {
        assertEquals("Untitled recipe", slotReplacement("C1", recipe("  "), null).incomingName)
    }

    @Test
    fun `names are trimmed`() {
        val r = slotReplacement("C2", recipe(" Tidewash Neg "), recipe(" Acros Night ", slot = "C2"))
        assertEquals("Tidewash Neg will replace Acros Night in C2.", r.text())
    }
}
