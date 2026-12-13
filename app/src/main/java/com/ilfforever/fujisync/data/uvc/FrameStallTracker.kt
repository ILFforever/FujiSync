package com.ilfforever.fujisync.data.uvc

/** How the feed looks right now, from frame arrival times alone. */
enum class FeedHealth {
    /** Stream asked for, no frame yet. The X-H2 took about 2.3 s for its first frame. */
    Starting,
    Live,
    /** A frame is late. The stream stays open: one 871 ms gap was seen on a healthy feed. */
    Stalled,
    /** No frame for a long while. Still not closed; the user decides to restart. */
    Lost,
    /** Never got a first frame. */
    NoFirstFrame,
}

data class FeedStats(
    val health: FeedHealth,
    val firstFrameMs: Long?,
    val fps: Float,
    val longestGapMs: Long,
    val frames: Long,
)

/**
 * Tracks frame arrival times so the monitor can tell a late frame from a dead feed.
 * [onFrame] is called from the native frame thread; [snapshot] from the UI. Bursts (several
 * frames in a few ms) are counted like any frame and never treated as an error.
 */
class FrameStallTracker(
    private val stallAfterMs: Long = 1_500,
    private val lostAfterMs: Long = 8_000,
    private val noFirstFrameAfterMs: Long = 10_000,
    private val fpsWindowMs: Long = 2_000,
) {
    private val times = LongArray(RING)
    private var head = 0
    private var count = 0
    private var startedAt = -1L
    private var firstFrameAt = -1L
    private var lastFrameAt = -1L
    private var longestGap = 0L
    private var frames = 0L

    @Synchronized
    fun begin(nowMs: Long) {
        head = 0
        count = 0
        startedAt = nowMs
        firstFrameAt = -1L
        lastFrameAt = -1L
        longestGap = 0L
        frames = 0L
    }

    @Synchronized
    fun onFrame(nowMs: Long) {
        if (startedAt < 0) return
        if (firstFrameAt < 0) firstFrameAt = nowMs
        if (lastFrameAt >= 0) longestGap = maxOf(longestGap, nowMs - lastFrameAt)
        lastFrameAt = nowMs
        frames++
        times[head] = nowMs
        head = (head + 1) % RING
        if (count < RING) count++
    }

    @Synchronized
    fun snapshot(nowMs: Long): FeedStats {
        val health = when {
            startedAt < 0 -> FeedHealth.Starting
            firstFrameAt < 0 && nowMs - startedAt >= noFirstFrameAfterMs -> FeedHealth.NoFirstFrame
            firstFrameAt < 0 -> FeedHealth.Starting
            nowMs - lastFrameAt >= lostAfterMs -> FeedHealth.Lost
            nowMs - lastFrameAt >= stallAfterMs -> FeedHealth.Stalled
            else -> FeedHealth.Live
        }
        return FeedStats(
            health = health,
            firstFrameMs = if (firstFrameAt >= 0) firstFrameAt - startedAt else null,
            fps = recentFps(nowMs),
            longestGapMs = longestGap,
            frames = frames,
        )
    }

    private fun recentFps(nowMs: Long): Float {
        val from = nowMs - fpsWindowMs
        var inWindow = 0
        for (i in 0 until count) {
            val t = times[(head - 1 - i + RING) % RING]
            if (t < from) break
            inWindow++
        }
        // Until a full window has passed since the first frame, divide by the time we have.
        val span = if (firstFrameAt in from..nowMs) (nowMs - firstFrameAt).coerceAtLeast(1) else fpsWindowMs
        return inWindow * 1000f / span
    }

    private companion object {
        const val RING = 512
    }
}
