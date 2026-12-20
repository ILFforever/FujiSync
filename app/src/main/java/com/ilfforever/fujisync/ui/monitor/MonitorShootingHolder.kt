package com.ilfforever.fujisync.ui.monitor

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.ilfforever.fujisync.data.monitor.IntervalShooter
import com.ilfforever.fujisync.data.monitor.IntervalState
import com.ilfforever.fujisync.data.monitor.LiveViewRecorder
import com.ilfforever.fujisync.data.uvc.WebcamLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Recording the live picture to the phone: whether it runs, since when, and the last result. */
data class PhoneRecording(
    val active: Boolean = false,
    /** Elapsed realtime when it started, for the timer on the picture. */
    val startedAt: Long = 0L,
    /** A line about the last recording: where it was saved, or why it stopped. */
    val message: String? = null,
)

/**
 * The Monitor page's shooting helpers that run over time: the interval shooter and recording
 * the live picture to the phone. Brackets run on the tether session itself. Everything here
 * stops when the page goes to the background.
 */
class MonitorShootingHolder(
    context: Context,
    private val scope: CoroutineScope,
    private val frames: StateFlow<Bitmap?>,
    shoot: () -> Unit,
) {
    val interval = IntervalShooter(scope, shoot)
    val intervalState: StateFlow<IntervalState> = interval.state

    private val recorder = LiveViewRecorder(context)
    private val _recording = MutableStateFlow(PhoneRecording())
    val recording: StateFlow<PhoneRecording> = _recording.asStateFlow()
    private var recordJob: Job? = null

    /** Starts recording the live picture, sized to the next frame. */
    fun startRecording() {
        if (recordJob?.isActive == true) return
        recordJob = scope.launch(Dispatchers.Default) {
            val first = frames.filterNotNull().first()
            val started = runCatching { recorder.start(first.width, first.height) }
            if (started.isFailure) {
                WebcamLog.e("phone recording: could not start", started.exceptionOrNull())
                _recording.value = PhoneRecording(message = "The phone could not start a recording.")
                return@launch
            }
            _recording.value = PhoneRecording(active = true, startedAt = SystemClock.elapsedRealtime())
            var problem: String? = null
            try {
                frames.filterNotNull().collect { recorder.addFrame(it) }
            } catch (e: Exception) {
                if (e !is CancellationException) {
                    WebcamLog.e("phone recording: frame failed", e)
                    problem = "The recording stopped early."
                }
            } finally {
                withContext(NonCancellable) {
                    val saved = runCatching { recorder.stop() }.getOrNull()
                    val line = when {
                        saved == null -> problem ?: "Nothing was recorded."
                        problem != null -> "$problem Saved ${saved.name} to ${saved.location}."
                        else -> "Saved ${saved.name} to ${saved.location}."
                    }
                    _recording.value = PhoneRecording(message = line)
                }
            }
        }
    }

    fun stopRecording() {
        recordJob?.cancel()
        recordJob = null
    }

    fun clearRecordingMessage() {
        if (!_recording.value.active) _recording.value = PhoneRecording()
    }

    /** Stops the interval and any recording, for when the page goes away. */
    fun stopAll() {
        interval.stop()
        stopRecording()
    }
}
