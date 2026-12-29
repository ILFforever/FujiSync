package com.ilfforever.fujisync.data.tether

import android.graphics.Bitmap

enum class ShotWatchPhase {
    Idle,
    Opening,
    /** Connected in tether mode and copying, waiting for the next shot. */
    Watching,
    NotTetherMode,
    Error,
}

enum class ShotStatus { Receiving, Saved, Failed }

/** One shot taken on the camera since the page opened. */
data class IncomingShot(
    val handle: Int,
    /** Session-unique key so recycled camera handles (after DeleteObject) never overwrite earlier shots. */
    val id: Int = handle,
    val filename: String,
    /** "JPEG", "RAF", "HEIF" or the file's own extension. */
    val kind: String,
    val sizeBytes: Long,
    val receivedBytes: Long = 0,
    val status: ShotStatus = ShotStatus.Receiving,
    /** Where it was saved, in words, once it is saved. */
    val savedTo: String? = null,
    val error: String? = null,
    val arrivedAtMillis: Long = System.currentTimeMillis(),
) {
    val percent: Int
        get() = if (sizeBytes <= 0) 0 else ((receivedBytes * 100) / sizeBytes).toInt().coerceIn(0, 100)

    /** A movie clip rather than a still. */
    val isClip: Boolean get() = kind == "MOV" || kind == "MP4"
}

data class TetherShotState(
    val phase: ShotWatchPhase = ShotWatchPhase.Idle,
    val modelName: String? = null,
    /** Newest first. */
    val shots: List<IncomingShot> = emptyList(),
    val error: String? = null,
) {
    val savedCount: Int get() = shots.count { it.status == ShotStatus.Saved }
}

/** A decoded picture and the shot it belongs to. */
class ShotPicture(val handle: Int, val bitmap: Bitmap)
