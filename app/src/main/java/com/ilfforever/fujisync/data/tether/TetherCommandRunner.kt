package com.ilfforever.fujisync.data.tether

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Runs the Monitor page's queued controls (shutter, record, focus, camera settings, brackets,
 * live view size and quality) on the session's IO coroutine, between frames, so they never
 * collide on USB.
 */
internal class TetherCommandRunner(
    private val controls: TetherControls,
    private val exposure: TetherExposureSettings,
    private val live: FujiLiveView,
    private val state: MutableStateFlow<TetherSessionState>,
    private val fail: (TetherPhase, String?) -> Unit,
) {
    /** Runs one command. Returns true when readouts should refresh right away. */
    suspend fun run(cmd: TetherCommand): Boolean {
        val current = state.value.readouts
        return when (cmd) {
            TetherCommand.TriggerShutter -> {
                publish(controls.triggerShutter())
                true
            }
            TetherCommand.ToggleMovieRecord -> {
                publish(controls.toggleMovieRecord(current.isRecording))
                true
            }
            TetherCommand.TriggerAf -> {
                publish(controls.triggerAf())
                false
            }
            is TetherCommand.TapToFocus -> {
                publish(controls.tapToFocus(cmd.nx, cmd.ny, current.movieMode))
                false
            }
            is TetherCommand.OpenExposurePicker -> {
                val picker = runCatching { exposure.readOptions(cmd.control, current.movieMode) }
                    .getOrElse { TetherExposurePickerState(control = cmd.control, writable = false, error = "Could not read options.") }
                state.update {
                    // Only publish if the user hasn't dismissed the sheet while loading.
                    if (it.exposurePicker?.control == cmd.control) it.copy(exposurePicker = picker) else it
                }
                false
            }
            is TetherCommand.SelectExposureOption -> {
                publish(exposure.setOption(cmd.control, current.movieMode, cmd.payload))
                true
            }
            // Close live view before changing 0xD174 or 0xD173, then reopen so the camera
            // reallocates its JPEG buffer and applies the new setting cleanly.
            is TetherCommand.SetLiveViewSize -> {
                reopenAround("size") { controls.setLiveViewSize(cmd.size) }
                false
            }
            is TetherCommand.SetLiveViewQuality -> {
                reopenAround("quality") { controls.setLiveViewQuality(cmd.quality) }
                false
            }
            is TetherCommand.Bracket -> {
                val line = TetherBracket(controls, exposure).shoot(cmd.frames, cmd.stepThirds, current.movieMode)
                state.update { it.copy(actionStatus = line) }
                true
            }
        }
    }

    private fun reopenAround(what: String, change: () -> Result<Unit>) {
        live.stop()
        val result = change()
        val reopened = runCatching { live.start() }.getOrNull()
        if (reopened != LiveViewStart.Started) {
            fail(TetherPhase.Error, "Live view did not restart after changing $what.")
            return
        }
        runCatching { controls.readLiveViewSettings() }.getOrNull()?.let { lv ->
            state.update { it.copy(liveViewSettings = lv) }
        }
        publish(result)
    }

    private fun publish(result: Result<Unit>) {
        result.exceptionOrNull()?.message?.let { msg ->
            state.update { it.copy(actionStatus = msg) }
        }
    }
}
