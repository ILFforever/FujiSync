package com.ilfforever.fujisync.data.monitor

/**
 * A 3D LUT read from an Adobe/Resolve .cube file. [values] holds size³ RGB triples, red
 * changing fastest, as the format lays them out.
 */
class CubeLut(
    val title: String?,
    val size: Int,
    val domainMin: FloatArray,
    val domainMax: FloatArray,
    val values: FloatArray,
) {
    /**
     * A ready-to-use table for previews: every RGB colour at 6 bits a channel (64³ entries)
     * mapped through the LUT with trilinear interpolation. A frame then costs one array read
     * a pixel. The 2 dropped bits a channel are invisible on a framing preview.
     */
    fun previewTable(): IntArray {
        val table = IntArray(TABLE_SIDE * TABLE_SIDE * TABLE_SIDE)
        val rgb = FloatArray(3)
        for (b in 0 until TABLE_SIDE) for (g in 0 until TABLE_SIDE) for (r in 0 until TABLE_SIDE) {
            sample(r * TABLE_STEP, g * TABLE_STEP, b * TABLE_STEP, rgb)
            table[(b * TABLE_SIDE + g) * TABLE_SIDE + r] =
                (0xFF shl 24) or (channel(rgb[0]) shl 16) or (channel(rgb[1]) shl 8) or channel(rgb[2])
        }
        return table
    }

    /** Maps one 0..1 colour through the LUT into [out]. */
    fun sample(r: Float, g: Float, b: Float, out: FloatArray) {
        val n = size - 1
        val fr = position(r, 0) * n
        val fg = position(g, 1) * n
        val fb = position(b, 2) * n
        val r0 = fr.toInt().coerceAtMost(n - 1).coerceAtLeast(0)
        val g0 = fg.toInt().coerceAtMost(n - 1).coerceAtLeast(0)
        val b0 = fb.toInt().coerceAtMost(n - 1).coerceAtLeast(0)
        val tr = fr - r0
        val tg = fg - g0
        val tb = fb - b0
        for (c in 0 until 3) {
            val c00 = lerp(at(r0, g0, b0, c), at(r0 + 1, g0, b0, c), tr)
            val c10 = lerp(at(r0, g0 + 1, b0, c), at(r0 + 1, g0 + 1, b0, c), tr)
            val c01 = lerp(at(r0, g0, b0 + 1, c), at(r0 + 1, g0, b0 + 1, c), tr)
            val c11 = lerp(at(r0, g0 + 1, b0 + 1, c), at(r0 + 1, g0 + 1, b0 + 1, c), tr)
            out[c] = lerp(lerp(c00, c10, tg), lerp(c01, c11, tg), tb)
        }
    }

    private fun position(v: Float, c: Int): Float =
        ((v - domainMin[c]) / (domainMax[c] - domainMin[c])).coerceIn(0f, 1f)

    private fun at(r: Int, g: Int, b: Int, c: Int): Float = values[((b * size + g) * size + r) * 3 + c]

    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

    private fun channel(v: Float): Int = (v * 255f + 0.5f).toInt().coerceIn(0, 255)

    companion object {
        const val TABLE_SIDE = 64
        private const val TABLE_STEP = 1f / (TABLE_SIDE - 1)

        /** The smallest and largest grid a .cube may declare here. 65 is the usual maximum. */
        const val MIN_SIZE = 2
        const val MAX_SIZE = 65

        /** Index into [previewTable] for an ARGB pixel. */
        fun tableIndex(argb: Int): Int {
            val r = (argb shr 18) and 0x3F
            val g = (argb shr 10) and 0x3F
            val b = (argb shr 2) and 0x3F
            return (b * TABLE_SIDE + g) * TABLE_SIDE + r
        }

        /** Reads a .cube file's text, or explains what is wrong with it. */
        fun parse(text: String): Result<CubeLut> = runCatching { parseOrThrow(text) }

        private fun parseOrThrow(text: String): CubeLut {
            var title: String? = null
            var size = 0
            val min = floatArrayOf(0f, 0f, 0f)
            val max = floatArrayOf(1f, 1f, 1f)
            var values: FloatArray? = null
            var count = 0
            text.lineSequence().forEach { raw ->
                val line = raw.substringBefore('#').trim()
                if (line.isEmpty()) return@forEach
                val first = line.substringBefore(' ').substringBefore('\t')
                when {
                    first == "TITLE" -> title = line.substringAfter("TITLE").trim().trim('"').ifBlank { null }
                    first == "LUT_1D_SIZE" -> throw IllegalArgumentException("This is a 1D LUT. Only 3D .cube LUTs work here.")
                    first == "LUT_3D_SIZE" -> {
                        size = line.split(WS)[1].toInt()
                        require(size in MIN_SIZE..MAX_SIZE) { "LUT size $size is outside $MIN_SIZE to $MAX_SIZE." }
                        values = FloatArray(size * size * size * 3)
                    }
                    first == "DOMAIN_MIN" -> readTriple(line, min)
                    first == "DOMAIN_MAX" -> readTriple(line, max)
                    first[0].isLetter() -> Unit // other keywords, such as LUT_3D_INPUT_RANGE in some exporters
                    else -> {
                        val table = values ?: throw IllegalArgumentException("The file has no LUT_3D_SIZE line before its values.")
                        val parts = line.split(WS)
                        require(parts.size >= 3) { "A value line does not have three numbers." }
                        require(count * 3 < table.size) { "The file has more values than its size says." }
                        for (c in 0 until 3) table[count * 3 + c] = parts[c].toFloat()
                        count++
                    }
                }
            }
            val table = values ?: throw IllegalArgumentException("Not a .cube LUT: no LUT_3D_SIZE line.")
            require(count == size * size * size) { "The file has $count values, but a $size-point LUT needs ${size * size * size}." }
            for (c in 0 until 3) require(max[c] > min[c]) { "DOMAIN_MAX must be above DOMAIN_MIN." }
            return CubeLut(title, size, min, max, table)
        }

        private fun readTriple(line: String, into: FloatArray) {
            val parts = line.split(WS)
            for (c in 0 until 3) into[c] = parts[c + 1].toFloat()
        }

        private val WS = Regex("\\s+")
    }
}
