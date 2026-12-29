package com.ilfforever.fujisync.data.tether

import com.ilfforever.fujisync.data.ptp.encodePtpString
import java.nio.BufferUnderflowException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

/** Camera settings the user can tap to adjust on the Monitor page, each picked on the sliding scale. */
enum class TetherExposureControl(val title: String) {
    Shutter("Shutter speed"),
    Aperture("Aperture"),
    Iso("ISO"),
    ExposureComp("Exposure compensation"),
    WhiteBalance("White balance"),
    FilmSimulation("Film simulation"),
}

/** One legal value returned by the camera's GetDevicePropDesc, ready to display and write back. */
data class TetherPropOption(
    val label: String,
    val payload: ByteArray,
    val selected: Boolean,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TetherPropOption) return false
        return label == other.label && selected == other.selected && payload.contentEquals(other.payload)
    }

    override fun hashCode(): Int {
        var result = label.hashCode()
        result = 31 * result + payload.contentHashCode()
        result = 31 * result + selected.hashCode()
        return result
    }
}

/** Live view frame size preset (0xD174). */
enum class LiveViewSize(val code: Int, val label: String) {
    Small(1, "S"),
    Medium(2, "M"),
    Large(3, "L"),
    ;

    companion object {
        fun fromCode(code: Int): LiveViewSize? = entries.firstOrNull { it.code == code }
    }
}

/** Live view JPEG quality preset (0xD173). */
enum class LiveViewQuality(val code: Int, val label: String) {
    Fine(1, "Fine"),
    Normal(2, "Normal"),
    Basic(3, "Basic"),
    ;

    companion object {
        fun fromCode(code: Int): LiveViewQuality? = entries.firstOrNull { it.code == code }
    }
}

/** Parsed tether property descriptor supporting INT16, UINT16, INT32, UINT32, and PTP String. */
internal data class TetherPropDesc(
    val propCode: Int,
    val dataType: Int,
    val writable: Boolean,
    val currentPayload: ByteArray,
    val enumPayloads: List<ByteArray> = emptyList(),
    val minInt: Int? = null,
    val maxInt: Int? = null,
)

/**
 * Pure parser and coordinate mapper for tether PTP properties, so every wire format can be
 * covered by JVM unit tests.
 */
internal object TetherWire {
    const val TYPE_INT16 = 0x0003
    const val TYPE_UINT16 = 0x0004
    const val TYPE_INT32 = 0x0005
    const val TYPE_UINT32 = 0x0006
    const val TYPE_STRING = 0xFFFF

    private const val FORM_RANGE = 1
    private const val FORM_ENUM = 2

    fun uint16Le(value: Int): ByteArray =
        ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(value.toShort()).array()

    fun int16Le(value: Int): ByteArray =
        ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN).putShort(value.toShort()).array()

    fun uint32Le(value: Int): ByteArray =
        ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array()

    fun parsePropDesc(payload: ByteArray): TetherPropDesc? {
        if (payload.size < 6) return null
        return try {
            val buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
            val propCode = buf.short.toInt() and 0xFFFF
            val dataType = buf.short.toInt() and 0xFFFF
            val writable = (buf.get().toInt() and 0xFF) == 1
            // Skip factory default, keep current value as raw bytes.
            readRawValue(buf, dataType) ?: return null
            val current = readRawValue(buf, dataType) ?: return null
            val formFlag = if (buf.hasRemaining()) buf.get().toInt() and 0xFF else 0

            when (formFlag) {
                FORM_RANGE -> {
                    val minRaw = readRawValue(buf, dataType) ?: return null
                    val maxRaw = readRawValue(buf, dataType) ?: return null
                    // Consume step if present.
                    if (buf.hasRemaining()) readRawValue(buf, dataType)
                    TetherPropDesc(
                        propCode = propCode,
                        dataType = dataType,
                        writable = writable,
                        currentPayload = current,
                        minInt = rawToSignedInt(minRaw, dataType),
                        maxInt = rawToSignedInt(maxRaw, dataType),
                    )
                }
                FORM_ENUM -> {
                    val count = buf.short.toInt() and 0xFFFF
                    val items = ArrayList<ByteArray>(count)
                    repeat(count) {
                        val raw = readRawValue(buf, dataType) ?: return null
                        items.add(raw)
                    }
                    TetherPropDesc(
                        propCode = propCode,
                        dataType = dataType,
                        writable = writable,
                        currentPayload = current,
                        enumPayloads = items,
                    )
                }
                else -> TetherPropDesc(propCode, dataType, writable, current)
            }
        } catch (_: BufferUnderflowException) {
            null
        }
    }

    /** Formats a raw property payload into a human label for the given exposure control. */
    fun formatOptionLabel(control: TetherExposureControl, movieMode: Boolean, payload: ByteArray): String? = when (control) {
        TetherExposureControl.Shutter -> if (movieMode) {
            com.ilfforever.fujisync.data.ptp.decodePtpString(payload)?.let(ReadoutFormat::movieShutter)
        } else {
            payload.u32()?.let(ReadoutFormat::shutter)
        }
        TetherExposureControl.Aperture -> payload.u16()?.let(ReadoutFormat::aperture)
        TetherExposureControl.Iso -> payload.i32()?.let(ReadoutFormat::iso)
        TetherExposureControl.ExposureComp -> payload.i16()?.let(CameraLookFormat::exposureComp)
        TetherExposureControl.WhiteBalance -> payload.u16()?.let { CameraLookFormat.whiteBalance(it) ?: "Mode %04X".format(it) }
        TetherExposureControl.FilmSimulation -> payload.u16()?.let { CameraLookFormat.filmSimulation(it) ?: "Film $it" }
    }

    /**
     * Maps a normalized tap point [nx, ny] in [0, 1] (top-left origin) to center-origin signed
     * integer grid coordinates in [-maxX, +maxX] × [-maxY, +maxY].
     */
    fun mapNormalizedToAfGrid(nx: Float, ny: Float, maxX: Int, maxY: Int): Pair<Int, Int> {
        val cx = ((nx.coerceIn(0f, 1f) * 2f - 1f) * maxX).roundToInt().coerceIn(-maxX, maxX)
        val cy = ((ny.coerceIn(0f, 1f) * 2f - 1f) * maxY).roundToInt().coerceIn(-maxY, maxY)
        return cx to cy
    }

    /** Extracts the AF box size (3rd integer) from a still AF point string like "0,0,2", preserving 0 if reported. */
    fun parseStillAfSize(text: String): Int =
        text.trim().split(',').getOrNull(2)?.trim()?.toIntOrNull() ?: 1

    /** Formats a still AF point payload string "X,Y,Size". */
    fun encodeStillAfPoint(x: Int, y: Int, size: Int): ByteArray =
        encodePtpString("$x,$y,$size")

    private fun readRawValue(buf: ByteBuffer, dataType: Int): ByteArray? {
        return when (dataType) {
            TYPE_INT16, TYPE_UINT16 -> {
                if (buf.remaining() < 2) return null
                ByteArray(2).also { buf.get(it) }
            }
            TYPE_INT32, TYPE_UINT32 -> {
                if (buf.remaining() < 4) return null
                ByteArray(4).also { buf.get(it) }
            }
            TYPE_STRING -> {
                if (!buf.hasRemaining()) return null
                val start = buf.position()
                val count = buf.get().toInt() and 0xFF
                val byteLen = count * 2
                if (buf.remaining() < byteLen) return null
                buf.position(start)
                ByteArray(1 + byteLen).also { buf.get(it) }
            }
            else -> null
        }
    }

    private fun rawToSignedInt(raw: ByteArray, dataType: Int): Int? = when (dataType) {
        TYPE_INT16 -> if (raw.size >= 2) ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).short.toInt() else null
        TYPE_UINT16 -> raw.u16()
        TYPE_INT32, TYPE_UINT32 -> raw.i32()
        else -> null
    }

    private fun ByteArray.i16(): Int? =
        if (size >= 2) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).short.toInt() else null

    private fun ByteArray.u16(): Int? =
        if (size >= 2) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).short.toInt() and 0xFFFF else null

    private fun ByteArray.i32(): Int? =
        if (size >= 4) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).int else null

    private fun ByteArray.u32(): Long? = i32()?.let { it.toLong() and 0xFFFFFFFFL }
}
