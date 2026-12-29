package com.ilfforever.fujisync.data.tether

import android.os.SystemClock
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.ptpResponseName
import com.ilfforever.fujisync.data.usb.OpenPtpConnection
import com.ilfforever.fujisync.data.usb.PtpEventCodes
import com.ilfforever.fujisync.data.usb.pollEvent
import com.ilfforever.fujisync.data.uvc.WebcamLog
import kotlinx.coroutines.CancellationException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Watches for new shots from inside the Monitor page's live view loop, on the same connection,
 * and copies each one to the phone through [ShotReceiver].
 *
 * It notices a new file two ways, because Fujifilm bodies are known to skip the standard event:
 * an ObjectAdded event on the interrupt endpoint, and a look at the camera's object list about
 * once a second. Only files taken after copying was switched on are pulled; older ones are left
 * alone. Every call is a read, and nothing is deleted from the camera.
 *
 * Problems never stop live view: after a failed look it waits and tries again, and after
 * [MAX_FAILURES] in a row it stops looking and says why in the feed.
 */
internal class ShotWatcher(
    private val connection: OpenPtpConnection,
    store: TetherShotStore,
    private val feed: ShotFeed,
    /** False once the Monitor page has closed, so a long copy stops instead of holding USB. */
    stillRunning: () -> Boolean,
) {
    private val tracker = NewShotTracker()
    private val receiver = ShotReceiver(connection, store, tracker, feed.sink, stillRunning)
    private var needsBaseline = true
    private var lastPoll = 0L
    private var failures = 0
    private var pausedUntil = 0L
    private var gaveUp = false

    /**
     * One short look for new files, called once per frame. With [copy] off nothing is read and
     * the next look takes a fresh baseline, so files taken meanwhile are never pulled later.
     * Pass [forcePoll] = true right after a shutter press or frame stall so a newly captured shot
     * is pulled and released from the camera's RAM buffer without waiting for the 1s poll timer.
     */
    fun step(copy: Boolean, forcePoll: Boolean = false) {
        if (!copy) {
            if (!needsBaseline || gaveUp) feed.setPhase(ShotWatchPhase.Idle)
            // Turning copying back on starts fresh, including after the watcher gave up.
            needsBaseline = true
            gaveUp = false
            failures = 0
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (gaveUp || (!forcePoll && now < pausedUntil)) return
        try {
            if (needsBaseline) {
                val handles = listHandles() ?: return backOff(now)
                tracker.setBaseline(handles)
                needsBaseline = false
                lastPoll = now
                failures = 0
                feed.setPhase(ShotWatchPhase.Watching)
                WebcamLog.i("monitor shots: watching, ${handles.size} object(s) already on the camera are left alone")
                return
            }
            var pollNow = forcePoll
            connection.pollEvent(EVENT_WAIT_MS)?.let { event ->
                if (event.code in PtpEventCodes.OBJECT_ADDED_CODES) {
                    event.firstParam?.takeIf(tracker::claim)?.let(receiver::receive)
                }
                // Capture complete or a Fuji event: check the list right away for the rest (RAW+JPEG).
                pollNow = pollNow || event.code != PtpEventCodes.OBJECT_ADDED || event.firstParam != TetherProtocol.LIVE_VIEW_HANDLE
            }
            if (pollNow || now - lastPoll >= POLL_EVERY_MS) {
                lastPoll = now
                val handles = listHandles() ?: return backOff(now)
                for (handle in tracker.unseen(handles)) {
                    if (tracker.claim(handle)) receiver.receive(handle)
                }
            }
            failures = 0
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            WebcamLog.w("monitor shots: USB error while looking for new files: ${e.message}")
            backOff(now)
        }
    }

    /**
     * Pulls and releases any shots currently sitting in the camera's tether buffer (e.g. when
     * InitiateOpenCapture was refused with 0xA002 because earlier shots were never deleted).
     * Returns how many handles were processed.
     */
    fun drainPending(): Int {
        val handles = listHandles()?.filter { it != TetherProtocol.LIVE_VIEW_HANDLE } ?: return 0
        if (handles.isEmpty()) return 0
        WebcamLog.i("monitor shots: draining ${handles.size} pending buffer object(s)")
        tracker.setBaseline(emptyList())
        needsBaseline = false
        lastPoll = SystemClock.elapsedRealtime()
        feed.setPhase(ShotWatchPhase.Watching)
        var count = 0
        for (handle in handles) {
            if (tracker.claim(handle)) {
                receiver.receive(handle)
                count++
            }
        }
        return count
    }

    private fun backOff(now: Long) {
        failures++
        pausedUntil = now + PAUSE_AFTER_FAILURE_MS
        if (failures >= MAX_FAILURES) {
            gaveUp = true
            feed.setPhase(ShotWatchPhase.Error, "The camera would not list new files while live view was on.")
        }
    }

    /** Every object handle the camera lists, across all its storage. Null when it refuses. */
    private fun listHandles(): List<Int>? {
        val tx = connection.executeCommand(
            code = PtpConstants.GET_OBJECT_HANDLES,
            params = listOf(ALL_STORAGE, 0, 0),
            timeoutMs = PtpConstants.STANDARD_TIMEOUT_MS * 2,
        )
        if (!tx.isOk) {
            WebcamLog.w("monitor shots: GetObjectHandles answered ${ptpResponseName(tx.response.code)}")
            return null
        }
        return readUInt32Array(tx.data?.payload ?: ByteArray(0))
    }

    private fun readUInt32Array(payload: ByteArray): List<Int> {
        if (payload.size < Int.SIZE_BYTES) return emptyList()
        val buffer = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.int
        if (count <= 0 || count.toLong() * Int.SIZE_BYTES > buffer.remaining()) return emptyList()
        return List(count) { buffer.int }
    }

    private companion object {
        const val ALL_STORAGE = 0xFFFFFFFF.toInt()
        /** Kept short: this runs between live view frames. */
        const val EVENT_WAIT_MS = 2
        const val POLL_EVERY_MS = 1_000L
        const val PAUSE_AFTER_FAILURE_MS = 3_000L
        const val MAX_FAILURES = 5
    }
}
