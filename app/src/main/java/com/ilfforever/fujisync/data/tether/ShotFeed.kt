package com.ilfforever.fujisync.data.tether

import android.graphics.Bitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * The shots and clips copied to the phone while the Monitor page is open, newest first, with
 * their small pictures. It outlives a reconnect, so the list stays until the page closes.
 */
class ShotFeed {
    private val _state = MutableStateFlow(TetherShotState())
    val state: StateFlow<TetherShotState> = _state.asStateFlow()

    private val _thumbnails = MutableStateFlow<Map<Int, Bitmap>>(emptyMap())
    /** Small pictures for the list, by object handle. Kept for the newest [MAX_SHOTS] shots. */
    val thumbnails: StateFlow<Map<Int, Bitmap>> = _thumbnails.asStateFlow()

    private val _latest = MutableStateFlow<ShotPicture?>(null)
    /** A screen-sized picture of the newest shot that has one. */
    val latest: StateFlow<ShotPicture?> = _latest.asStateFlow()

    internal fun setPhase(phase: ShotWatchPhase, error: String? = null) {
        _state.update { it.copy(phase = phase, error = error) }
    }

    internal val sink: ShotSink = object : ShotSink {
        override fun upsert(shot: IncomingShot) {
            _state.update { state ->
                val kept = state.shots.firstOrNull { it.handle == shot.handle }
                val shots = if (kept == null) {
                    listOf(shot) + state.shots
                } else {
                    val merged = shot.copy(arrivedAtMillis = kept.arrivedAtMillis)
                    state.shots.map { if (it.handle == shot.handle) merged else it }
                }
                state.copy(shots = shots.take(MAX_SHOTS))
            }
        }

        override fun thumbnail(handle: Int, bitmap: Bitmap) {
            val keep = _state.value.shots.map { it.handle }.toSet() + handle
            _thumbnails.update { (it + (handle to bitmap)).filterKeys { key -> key in keep } }
        }

        override fun latest(handle: Int, bitmap: Bitmap) {
            // Shots are received one at a time in the order they came, so the last picture is the newest.
            _latest.value = ShotPicture(handle, bitmap)
        }
    }

    private companion object {
        const val MAX_SHOTS = 60
    }
}
