package com.ilfforever.fujisync.ui.compare

import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.domain.model.FujiPropertyCode
import com.ilfforever.fujisync.domain.model.RecipePreset
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.toUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeDiffTest {

    private val base = mapOf(
        FujiPropertyCode.FilmSimulation to 1,
        FujiPropertyCode.DynamicRange to 200,
        FujiPropertyCode.DRangePriority to 0,
        FujiPropertyCode.HighlightTone to 0,
        FujiPropertyCode.ShadowTone to 0,
        FujiPropertyCode.WhiteBalance to 2,
        FujiPropertyCode.WbShiftRed to 0,
        FujiPropertyCode.WbShiftBlue to 0,
    )

    private fun recipe(
        name: String = "Street",
        slot: CameraSlot = CameraSlot.C1,
        overrides: Map<FujiPropertyCode, Int> = emptyMap(),
    ): RecipeUiModel = RecipePreset(slot = slot, name = name, properties = base + overrides).toUiModel()

    private fun RecipeDiff.row(label: String) = rows.single { it.label == label }

    @Test
    fun `same recipe matches camera`() {
        val diff = diffRecipes(recipe(), recipe())
        assertTrue(diff.identical)
        assertEquals(0, diff.settingsChanged)
        assertEquals("MATCHES CAMERA", diff.summaryLabel())
    }

    @Test
    fun `library copy without a slot still matches the camera slot it came from`() {
        val onCamera = recipe(slot = CameraSlot.C4)
        val inLibrary = onCamera.copy(slot = "", libraryId = "lib-1")
        assertTrue(diffRecipes(onCamera, inLibrary).identical)
    }

    @Test
    fun `changed tone value is reported with old and new values`() {
        val diff = diffRecipes(
            current = recipe(overrides = mapOf(FujiPropertyCode.HighlightTone to -10)),
            incoming = recipe(overrides = mapOf(FujiPropertyCode.HighlightTone to 20)),
        )
        val hl = diff.row("Highlight Tone")
        assertTrue(hl.changed)
        assertEquals(DiffSection.Tone, hl.section)
        assertEquals("−1", hl.current)
        assertEquals("+2", hl.incoming)
        assertEquals(1, diff.settingsChanged)
        assertEquals("1 SETTING DIFFERS", diff.summaryLabel())
    }

    @Test
    fun `several changes are counted`() {
        val diff = diffRecipes(
            current = recipe(),
            incoming = recipe(
                overrides = mapOf(
                    FujiPropertyCode.FilmSimulation to 2,
                    FujiPropertyCode.ShadowTone to 10,
                    FujiPropertyCode.WbShiftRed to 3,
                ),
            ),
        )
        assertEquals(3, diff.settingsChanged)
        assertEquals("3 SETTINGS DIFFER", diff.summaryLabel())
        assertTrue(diff.row(RecipeDiff.SIM_LABEL).changed)
    }

    @Test
    fun `name only change is not counted as a setting`() {
        val diff = diffRecipes(recipe(name = "Old"), recipe(name = "New"))
        assertFalse(diff.identical)
        assertTrue(diff.nameChanged)
        assertEquals(0, diff.settingsChanged)
        assertEquals("NAME DIFFERS", diff.summaryLabel())
    }

    @Test
    fun `blank camera name differs from a real name instead of showing the slot label`() {
        val diff = diffRecipes(recipe(name = ""), recipe(name = "Kodachrome"))
        assertEquals(DIFF_EMPTY, diff.row(RecipeDiff.NAME_LABEL).current)
        assertTrue(diff.nameChanged)
    }

    @Test
    fun `slot that was never read is flagged and shows empty current values`() {
        val diff = diffRecipes(current = null, incoming = recipe())
        assertTrue(diff.currentMissing)
        assertFalse(diff.identical)
        assertEquals("SLOT NOT READ", diff.summaryLabel())
        assertTrue(diff.rows.all { it.current == DIFF_EMPTY })
    }

    @Test
    fun `library label spellings are compared as the camera would store them`() {
        val onCamera = recipe()
        val inLibrary = onCamera.copy(effects = onCamera.effects + ("Dynamic Range" to "DR 200"))
        assertTrue(diffRecipes(onCamera, inLibrary).identical)
    }

    @Test
    fun `dynamic range is ignored while D Range Priority is active`() {
        val drp = mapOf(FujiPropertyCode.DRangePriority to 2)
        val diff = diffRecipes(
            current = recipe(overrides = drp + (FujiPropertyCode.DynamicRange to 100)),
            incoming = recipe(overrides = drp + (FujiPropertyCode.DynamicRange to 400)),
        )
        assertTrue(diff.identical)
        assertEquals(DIFF_EMPTY, diff.row("Dynamic Range").incoming)
    }

    @Test
    fun `colour-only settings are ignored under a mono simulation`() {
        val mono = mapOf(FujiPropertyCode.FilmSimulation to 6)
        val diff = diffRecipes(
            current = recipe(overrides = mono + (FujiPropertyCode.ColorChrome to 2)),
            incoming = recipe(overrides = mono + (FujiPropertyCode.ColorChrome to 3)),
        )
        assertTrue(diff.identical)
    }

    @Test
    fun `switching from colour to mono shows colour rows going empty`() {
        val diff = diffRecipes(
            current = recipe(overrides = mapOf(FujiPropertyCode.WbShiftRed to 2)),
            incoming = recipe(overrides = mapOf(FujiPropertyCode.FilmSimulation to 6)),
        )
        val shiftR = diff.row("WB Shift R")
        assertEquals("+2", shiftR.current)
        assertEquals(DIFF_EMPTY, shiftR.incoming)
        assertTrue(shiftR.changed)
    }

    @Test
    fun `rows follow section order`() {
        val sections = diffRecipes(recipe(), recipe()).rows.map { it.section }.distinct()
        assertEquals(DiffSection.entries.toList(), sections)
    }
}
