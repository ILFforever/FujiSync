package com.ilfforever.fujisync.data.uvc

/** What the camera says it will send, read from its own USB descriptors. */
enum class UvcWireFormat(val label: String, val drawable: Boolean) {
    Mjpeg("MJPEG", true),
    Uncompressed("Uncompressed", true),
    FrameBased("Frame based", false),
    StreamBased("Stream based", false),
}

data class UvcDescriptorFormat(
    val format: UvcWireFormat,
    /** Four-letter code from the format GUID when there is one (YUY2, NV12, H264). */
    val fourCc: String?,
    val sizes: List<Pair<Int, Int>>,
) {
    val label: String get() = if (fourCc != null) "${format.label} ($fourCc)" else format.label
}

/**
 * Reads the VideoStreaming format and frame descriptors out of a device's raw descriptors
 * (UsbDeviceConnection.getRawDescriptors). This answers which wire format the body uses,
 * which the UVC library cannot tell us when it is not MJPEG or YUYV. Read only.
 */
object UvcDescriptorParser {
    private const val TYPE_INTERFACE = 0x04
    private const val TYPE_CS_INTERFACE = 0x24

    private const val VS_FORMAT_UNCOMPRESSED = 0x04
    private const val VS_FRAME_UNCOMPRESSED = 0x05
    private const val VS_FORMAT_MJPEG = 0x06
    private const val VS_FRAME_MJPEG = 0x07
    private const val VS_FORMAT_FRAME_BASED = 0x10
    private const val VS_FRAME_FRAME_BASED = 0x11
    private const val VS_FORMAT_STREAM_BASED = 0x12

    fun parse(raw: ByteArray): List<UvcDescriptorFormat> {
        val formats = mutableListOf<UvcDescriptorFormat>()
        var inVideoStreaming = false
        var i = 0
        while (i + 2 <= raw.size) {
            val length = raw.u8(i)
            if (length < 2 || i + length > raw.size) break
            val type = raw.u8(i + 1)
            if (type == TYPE_INTERFACE && length >= 9) {
                inVideoStreaming = raw.u8(i + 5) == 0x0E && raw.u8(i + 6) == 0x02
            } else if (type == TYPE_CS_INTERFACE && inVideoStreaming && length >= 3) {
                when (val subtype = raw.u8(i + 2)) {
                    VS_FORMAT_MJPEG -> formats += UvcDescriptorFormat(UvcWireFormat.Mjpeg, null, emptyList())
                    VS_FORMAT_UNCOMPRESSED, VS_FORMAT_FRAME_BASED -> {
                        val format = if (subtype == VS_FORMAT_UNCOMPRESSED) UvcWireFormat.Uncompressed else UvcWireFormat.FrameBased
                        val fourCc = if (length >= 9) raw.fourCc(i + 5) else null
                        formats += UvcDescriptorFormat(format, fourCc, emptyList())
                    }
                    VS_FORMAT_STREAM_BASED -> formats += UvcDescriptorFormat(UvcWireFormat.StreamBased, null, emptyList())
                    VS_FRAME_UNCOMPRESSED, VS_FRAME_MJPEG, VS_FRAME_FRAME_BASED -> if (length >= 9 && formats.isNotEmpty()) {
                        val size = raw.u16(i + 5) to raw.u16(i + 7)
                        val last = formats.removeAt(formats.lastIndex)
                        formats += last.copy(sizes = last.sizes + size)
                    }
                }
            }
            i += length
        }
        return formats
    }

    private fun ByteArray.u8(at: Int) = this[at].toInt() and 0xFF
    private fun ByteArray.u16(at: Int) = u8(at) or (u8(at + 1) shl 8)

    private fun ByteArray.fourCc(at: Int): String? {
        val chars = (0 until 4).map { u8(at + it) }
        if (chars.any { it !in 0x20..0x7E }) return null
        return chars.joinToString("") { it.toChar().toString() }.trim().ifEmpty { null }
    }
}
