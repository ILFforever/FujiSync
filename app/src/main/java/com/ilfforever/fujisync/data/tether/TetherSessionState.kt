package com.ilfforever.fujisync.data.tether

enum class TetherPhase { Idle, Opening, Streaming, NotTetherMode, Refused, Error }

data class TetherSessionState(
    val phase: TetherPhase = TetherPhase.Idle,
    val modelName: String? = null,
    val readouts: TetherReadouts = TetherReadouts(),
    val frameSize: Pair<Int, Int>? = null,
    val liveViewSettings: TetherLiveViewSettings = TetherLiveViewSettings(),
    val exposurePicker: TetherExposurePickerState? = null,
    val actionStatus: String? = null,
    val error: String? = null,
)

/** A control the user asked for, queued so it runs between frames on the session's IO thread. */
internal sealed interface TetherCommand {
    data object TriggerShutter : TetherCommand
    data object ToggleMovieRecord : TetherCommand
    data object TriggerAf : TetherCommand
    data class TapToFocus(val nx: Float, val ny: Float) : TetherCommand
    data class OpenExposurePicker(val control: TetherExposureControl) : TetherCommand
    data class SelectExposureOption(val control: TetherExposureControl, val payload: ByteArray) : TetherCommand
    data class SetLiveViewSize(val size: LiveViewSize) : TetherCommand
    data class SetLiveViewQuality(val quality: LiveViewQuality) : TetherCommand
    data class Bracket(val frames: Int, val stepThirds: Int) : TetherCommand
}
