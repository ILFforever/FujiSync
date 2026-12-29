package com.ilfforever.fujisync.data.monitor

/**
 * Punch-in on the live picture, to check focus. [level] is the zoom (1 is the whole frame) and
 * [centerX], [centerY] the point of the frame in the middle of the screen, as 0 to 1 of the
 * frame. Pure, so the math is unit tested; the page draws it and nothing is sent to the camera.
 */
data class PunchIn(
    val level: Float = 1f,
    val centerX: Float = 0.5f,
    val centerY: Float = 0.5f,
) {
    val on: Boolean get() = level > 1f

    /** The next step on the zoom button: whole frame, 2x, 4x, then back. Starts in the middle. */
    fun next(): PunchIn {
        val nextLevel = LEVELS.firstOrNull { it > level } ?: 1f
        return if (nextLevel == 1f) PunchIn() else copy(level = nextLevel).clamped()
    }

    /** Moves the view by [dx], [dy] of the screen. A drag to the right shows more of the left. */
    fun pan(dx: Float, dy: Float): PunchIn {
        if (!on) return this
        return copy(centerX = centerX - dx / level, centerY = centerY - dy / level).clamped()
    }

    /** A point on the screen, as 0 to 1 of the picture area, to the same point of the frame. */
    fun toFrame(nx: Float, ny: Float): Pair<Float, Float> {
        val fx = centerX + (nx - 0.5f) / level
        val fy = centerY + (ny - 0.5f) / level
        return fx.coerceIn(0f, 1f) to fy.coerceIn(0f, 1f)
    }

    /** Keeps the view inside the frame, so no black shows at the edges. */
    private fun clamped(): PunchIn {
        val half = 0.5f / level
        return copy(centerX = centerX.coerceIn(half, 1f - half), centerY = centerY.coerceIn(half, 1f - half))
    }

    val label: String get() = if (on) "${level.toInt()}×" else "Off"

    companion object {
        val LEVELS = listOf(2f, 4f)
    }
}
