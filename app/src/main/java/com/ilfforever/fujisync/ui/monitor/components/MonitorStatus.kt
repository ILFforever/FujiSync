package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.uvc.FeedHealth
import com.ilfforever.fujisync.ui.monitor.MonitorStage
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/** A short line over the picture after a control the camera turned down. */
@Composable
internal fun ActionStatusNote(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        fontFamily = SansFamily,
        fontSize = 12.sp,
        color = Color.White,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.78f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

/** The word in the top bar's right corner, and its color. */
internal fun statusFor(stage: MonitorStage, health: FeedHealth?): Pair<String, Color> = when {
    stage == MonitorStage.Opening -> "OPENING" to TextMuted
    stage != MonitorStage.Streaming -> "NO PICTURE" to TextMuted
    health == FeedHealth.Live -> "LIVE" to Gold
    health == FeedHealth.Stalled -> "WAITING" to TextMuted
    health == FeedHealth.Lost || health == FeedHealth.NoFirstFrame -> "NO FRAMES" to TextMuted
    else -> "STARTING" to TextMuted
}
