package com.ilfforever.fujisync.data.monitor

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Where an interval run stands. [total] of 0 means it runs until stopped. */
data class IntervalState(
    val running: Boolean = false,
    val taken: Int = 0,
    val total: Int = 0,
    val everySeconds: Int = 0,
    /** Seconds until the next shot, counting down. */
    val nextIn: Int = 0,
)

/**
 * Presses the shutter every so many seconds, for a time-lapse or a long series. The first shot
 * goes at once. It only asks for shots; the tether session queues each one between frames.
 */
class IntervalShooter(private val scope: CoroutineScope, private val shoot: () -> Unit) {
    private val _state = MutableStateFlow(IntervalState())
    val state: StateFlow<IntervalState> = _state.asStateFlow()
    private var job: Job? = null

    fun start(everySeconds: Int, total: Int) {
        stop()
        _state.value = IntervalState(running = true, total = total, everySeconds = everySeconds)
        job = scope.launch {
            var taken = 0
            while (isActive && (total == 0 || taken < total)) {
                shoot()
                taken++
                if (total != 0 && taken >= total) break
                for (left in everySeconds downTo 1) {
                    _state.value = _state.value.copy(taken = taken, nextIn = left)
                    delay(1_000L)
                }
            }
            _state.value = _state.value.copy(running = false, taken = taken, nextIn = 0)
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        if (_state.value.running) _state.value = _state.value.copy(running = false, nextIn = 0)
    }
}
