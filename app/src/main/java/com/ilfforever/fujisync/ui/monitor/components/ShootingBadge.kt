package com.ilfforever.fujisync.ui.monitor.components

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.monitor.IntervalState
import com.ilfforever.fujisync.ui.monitor.PhoneRecording
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import kotlinx.coroutines.delay

private val Scrim = Color.Black.copy(alpha = 0.55f)

/**
 * A line over the picture while the phone is shooting on its own: the interval count and the
 * time on a phone recording, each with a STOP word, so either can end without opening the
 * settings. Draws nothing when neither runs.
 */
@Composable
internal fun ShootingBadge(
    interval: IntervalState,
    recording: PhoneRecording,
    onStopInterval: () -> Unit,
    onStopRecording: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!interval.running && !recording.active) return
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (interval.running) {
            val count = if (interval.total == 0) "${interval.taken}" else "${interval.taken} of ${interval.total}"
            BadgeLine(text = "INTERVAL $count   NEXT ${interval.nextIn}s", onStop = onStopInterval, stopLabel = "Stop interval")
        }
        if (recording.active) {
            var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
            LaunchedEffect(recording.startedAt) {
                while (true) {
                    now = SystemClock.elapsedRealtime()
                    delay(500L)
                }
            }
            BadgeLine(text = "PHONE REC ${clock(now - recording.startedAt)}", onStop = onStopRecording, stopLabel = "Stop recording")
        }
    }
}

@Composable
private fun BadgeLine(text: String, onStop: () -> Unit, stopLabel: String) {
    Row(
        modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(6.dp)).background(Scrim),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            fontFamily = MonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = Gold,
            modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 6.dp),
        )
        Text(
            text = "STOP",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            color = Color.White,
            modifier = Modifier
                .clickable(onClickLabel = stopLabel, onClick = onStop)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

private fun clock(millis: Long): String {
    val total = (millis / 1000).coerceAtLeast(0)
    return "%02d:%02d".format(total / 60, total % 60)
}
