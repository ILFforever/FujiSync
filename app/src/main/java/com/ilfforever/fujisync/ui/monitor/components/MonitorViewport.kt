package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.uvc.FeedHealth
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.theme.SansFamily

private val Scrim = Color.Black.copy(alpha = 0.62f)
private val OnVideo = Color.White
private val OnVideoMuted = Color.White.copy(alpha = 0.68f)

/**
 * The picture, kept at its aspect ratio, with [picture] drawing the frames (tether image or
 * webcam surface). Messages sit over the picture rather than replacing it, so a late frame
 * never blanks it.
 */
@Composable
internal fun MonitorViewport(
    aspectRatio: Float,
    health: FeedHealth?,
    opening: Boolean,
    startingHint: String,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
    picture: @Composable () -> Unit,
) {
    Box(modifier = modifier.aspectRatio(aspectRatio).background(Color.Black)) {
        picture()
        when {
            opening -> CenterNote("Opening the camera", "Allow USB access if Android asks.")
            health == FeedHealth.Starting || health == null -> CenterNote("Starting the feed", startingHint)
            health == FeedHealth.NoFirstFrame -> CenterNote(
                title = "No picture yet",
                body = "Check that the cable carries data, then restart the feed.",
                action = "Restart feed",
                onAction = onRestart,
            )
            health == FeedHealth.Lost -> CenterNote(
                title = "The picture stopped",
                body = "No frames for 8 seconds. The camera is still connected.",
                action = "Restart feed",
                onAction = onRestart,
            )
            health == FeedHealth.Stalled -> Text(
                text = "Waiting for frames",
                fontFamily = SansFamily,
                fontSize = 12.sp,
                color = OnVideo,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .background(Scrim)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
            else -> Unit
        }
    }
}

@Composable
private fun CenterNote(
    title: String,
    body: String,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize().background(Scrim), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.widthIn(max = 300.dp).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = OnVideo)
            Text(
                text = body,
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = OnVideoMuted,
                textAlign = TextAlign.Center,
            )
            if (action != null) {
                Box(modifier = Modifier.padding(top = 8.dp).widthIn(max = 220.dp)) {
                    PrimaryCTA(label = action, onClick = onAction, secondary = true)
                }
            }
        }
    }
}
