package com.ilfforever.fujisync.data.monitor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CubeLutTest {

    /** A 2-point identity LUT, red changing fastest as the format requires. */
    private val identity = """
        # made by hand
        TITLE "Identity"
        LUT_3D_SIZE 2
        0 0 0
        1 0 0
        0 1 0
        1 1 0
        0 0 1
        1 0 1
        0 1 1
        1 1 1
    """.trimIndent()

    @Test
    fun readsTitleSizeAndValues() {
        val lut = CubeLut.parse(identity).getOrThrow()
        assertEquals("Identity", lut.title)
        assertEquals(2, lut.size)
        assertEquals(24, lut.values.size)
    }

    @Test
    fun identityLeavesColoursAlone() {
        val lut = CubeLut.parse(identity).getOrThrow()
        val out = FloatArray(3)
        lut.sample(0.25f, 0.5f, 0.75f, out)
        assertEquals(0.25f, out[0], 1e-5f)
        assertEquals(0.5f, out[1], 1e-5f)
        assertEquals(0.75f, out[2], 1e-5f)
    }

    @Test
    fun previewTableMatchesThePixelItIndexes() {
        val table = CubeLut.parse(identity).getOrThrow().previewTable()
        val pixel = 0xFF8040C0.toInt()
        val mapped = table[CubeLut.tableIndex(pixel)]
        // 6 bits a channel: each channel lands within 4 levels of the original.
        assertTrue(kotlin.math.abs(((mapped shr 16) and 0xFF) - 0x80) <= 4)
        assertTrue(kotlin.math.abs(((mapped shr 8) and 0xFF) - 0x40) <= 4)
        assertTrue(kotlin.math.abs((mapped and 0xFF) - 0xC0) <= 4)
    }

    @Test
    fun turnsDownOneDLutsAndShortFiles() {
        assertTrue(CubeLut.parse("LUT_1D_SIZE 2\n0 0 0\n1 1 1").isFailure)
        assertTrue(CubeLut.parse("LUT_3D_SIZE 2\n0 0 0\n1 1 1").isFailure)
        assertTrue(CubeLut.parse("not a lut").isFailure)
    }

    @Test
    fun honoursTheDomain() {
        val text = identity.replace("LUT_3D_SIZE 2", "LUT_3D_SIZE 2\nDOMAIN_MIN 0 0 0\nDOMAIN_MAX 2 2 2")
        val lut = CubeLut.parse(text).getOrThrow()
        val out = FloatArray(3)
        lut.sample(1f, 1f, 1f, out)
        assertEquals(0.5f, out[0], 1e-5f)
    }
}
