package com.ilfforever.fujisync.data.tether

import com.ilfforever.fujisync.data.ptp.decodePtpString
import com.ilfforever.fujisync.data.ptp.encodePtpString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class TetherWireTest {

    @Test
    fun parsePropDesc_uint16ApertureEnum() {
        val bytes = buildPropDesc(
            propCode = TetherProtocol.F_NUMBER,
            dataType = TetherWire.TYPE_UINT16,
            writable = true,
            defaultVal = TetherWire.uint16Le(280),
            currentVal = TetherWire.uint16Le(400),
            form = 2,
            enumItems = listOf(
                TetherWire.uint16Le(200),
                TetherWire.uint16Le(280),
                TetherWire.uint16Le(400),
            ),
        )
        val desc = TetherWire.parsePropDesc(bytes)
        assertNotNull(desc)
        assertTrue(desc!!.writable)
        assertEquals(3, desc.enumPayloads.size)
        assertEquals(
            listOf("f/2", "f/2.8", "f/4"),
            desc.enumPayloads.map { TetherWire.formatOptionLabel(TetherExposureControl.Aperture, false, it) },
        )
        assertTrue(desc.enumPayloads[2].contentEquals(desc.currentPayload))
    }

    @Test
    fun parsePropDesc_stringMovieShutterEnum() {
        val bytes = buildPropDesc(
            propCode = TetherProtocol.MOVIE_SHUTTER,
            dataType = TetherWire.TYPE_STRING,
            writable = true,
            defaultVal = encodePtpString("1,50.0"),
            currentVal = encodePtpString("1,100.0"),
            form = 2,
            enumItems = listOf(
                encodePtpString("1,50.0"),
                encodePtpString("1,100.0"),
                encodePtpString("1,24.8"),
            ),
        )
        val desc = TetherWire.parsePropDesc(bytes)
        assertNotNull(desc)
        assertEquals(
            listOf("1/50", "1/100", "1/24.8"),
            desc!!.enumPayloads.map { TetherWire.formatOptionLabel(TetherExposureControl.Shutter, true, it) },
        )
    }

    @Test
    fun parsePropDesc_int16RangeBoundsForMovieAf() {
        val out = ByteArrayOutputStream()
        out.write(TetherWire.uint16Le(TetherProtocol.MOVIE_AF_X))
        out.write(TetherWire.uint16Le(TetherWire.TYPE_INT16))
        out.write(1)
        out.write(TetherWire.int16Le(0))
        out.write(TetherWire.int16Le(0))
        out.write(1) // RangeForm
        out.write(TetherWire.int16Le(-6))
        out.write(TetherWire.int16Le(6))
        out.write(TetherWire.int16Le(1))

        val desc = TetherWire.parsePropDesc(out.toByteArray())
        assertNotNull(desc)
        assertEquals(-6, desc!!.minInt)
        assertEquals(6, desc.maxInt)
    }

    @Test
    fun parsePropDesc_readOnlyFlag() {
        val bytes = buildPropDesc(
            propCode = TetherProtocol.EXPOSURE_INDEX,
            dataType = TetherWire.TYPE_UINT32,
            writable = false,
            defaultVal = TetherWire.uint32Le(200),
            currentVal = TetherWire.uint32Le(400),
            form = 2,
            enumItems = listOf(TetherWire.uint32Le(200), TetherWire.uint32Le(400)),
        )
        val desc = TetherWire.parsePropDesc(bytes)
        assertNotNull(desc)
        assertFalse(desc!!.writable)
        assertEquals("ISO 400", TetherWire.formatOptionLabel(TetherExposureControl.Iso, false, desc.currentPayload))
    }

    @Test
    fun mapNormalizedToAfGrid_mapsCenterAndCorners() {
        assertEquals(0 to 0, TetherWire.mapNormalizedToAfGrid(0.5f, 0.5f, 6, 4))
        assertEquals(-6 to -4, TetherWire.mapNormalizedToAfGrid(0f, 0f, 6, 4))
        assertEquals(6 to 4, TetherWire.mapNormalizedToAfGrid(1f, 1f, 6, 4))
        assertEquals(-12 to 8, TetherWire.mapNormalizedToAfGrid(0f, 1f, 12, 8))
    }

    @Test
    fun stillAfPoint_preservesSizeAndEncodesString() {
        assertEquals(3, TetherWire.parseStillAfSize("-2,1,3"))
        assertEquals(1, TetherWire.parseStillAfSize("bad"))
        val encoded = TetherWire.encodeStillAfPoint(-3, 2, 3)
        assertEquals("-3,2,3", decodePtpString(encoded))
    }

    private fun buildPropDesc(
        propCode: Int,
        dataType: Int,
        writable: Boolean,
        defaultVal: ByteArray,
        currentVal: ByteArray,
        form: Int,
        enumItems: List<ByteArray>,
    ): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(TetherWire.uint16Le(propCode))
        out.write(TetherWire.uint16Le(dataType))
        out.write(if (writable) 1 else 0)
        out.write(defaultVal)
        out.write(currentVal)
        out.write(form)
        if (form == 2) {
            out.write(TetherWire.uint16Le(enumItems.size))
            enumItems.forEach { out.write(it) }
        }
        return out.toByteArray()
    }
}
