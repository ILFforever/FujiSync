package com.ilfforever.fujisync.data.tether

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** Which exposure compensation values a bracket shoots at. Pure, so it is unit tested. */
internal object BracketPlan {

    /**
     * The values, in thousandths of a stop, for [frames] shots [stepThirds] thirds of a stop apart
     * around [current], in the order Fujifilm shoots a bracket: the metered frame, then under and
     * over, widening. Each is matched to the nearest value the camera lists in [available]. Null
     * when the bracket would reach past the camera's range.
     */
    fun targets(available: List<Int>, current: Int, frames: Int, stepThirds: Int): List<Int>? {
        if (available.isEmpty() || frames < 1) return null
        val offsets = listOf(0) + (1..frames / 2).flatMap { listOf(-it, it) }
        return offsets.map { k ->
            val wanted = (current + k * stepThirds * 1000.0 / 3).roundToInt()
            available.minByOrNull { abs(it - wanted) }?.takeIf { abs(it - wanted) <= MATCH_THOUSANDTHS } ?: return null
        }
    }

    private const val MATCH_THOUSANDTHS = 60
}

/**
 * Shoots an exposure bracket by stepping the camera's exposure compensation between shots, then
 * puts it back where it was. Runs on the session's IO coroutine, so the picture pauses for the
 * length of the bracket. Stills only.
 */
internal class TetherBracket(
    private val controls: TetherControls,
    private val exposure: TetherExposureSettings,
) {
    /** Returns a line for the page: how many frames were taken, or why the bracket stopped. */
    suspend fun shoot(frames: Int, stepThirds: Int, movieMode: Boolean): String {
        if (movieMode) return "Bracketing is for stills. Switch the camera to stills mode."
        val picker = exposure.readOptions(TetherExposureControl.ExposureComp, movieMode = false)
        if (!picker.writable) {
            return "The camera's exposure compensation is locked, so the bracket did not start."
        }
        val values = picker.options.mapNotNull { option -> option.payload.i16()?.let { it to option } }
        val original = values.firstOrNull { it.second.selected } ?: return "The camera did not say its exposure compensation."
        val targets = BracketPlan.targets(values.map { it.first }, original.first, frames, stepThirds)
            ?: return "That bracket reaches past the camera's exposure compensation range."
        var taken = 0
        try {
            for (target in targets) {
                exposure.setOption(TetherExposureControl.ExposureComp, false, TetherWire.int16Le(target)).getOrThrow()
                delay(SETTLE_MS)
                controls.triggerShutter().getOrThrow()
                taken++
                delay(SHOT_GAP_MS)
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            return "The bracket stopped after $taken of ${targets.size}: ${e.message}"
        } finally {
            exposure.setOption(TetherExposureControl.ExposureComp, false, original.second.payload)
        }
        return "Bracket of $taken taken."
    }

    private fun ByteArray.i16(): Int? =
        if (size >= 2) ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).short.toInt() else null

    private companion object {
        /** Lets the new value land before the shutter. */
        const val SETTLE_MS = 250L
        /** Room for the shot to finish and save. Longer exposures than about a second need more. */
        const val SHOT_GAP_MS = 1_500L
    }
}
