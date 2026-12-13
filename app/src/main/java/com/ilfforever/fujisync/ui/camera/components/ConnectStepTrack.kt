package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val TrackLabels = listOf("USB MODE", "CABLE", "SCAN, ALLOW")

/**
 * Three hairline bars across the top of the animation, one per step, that fill in gold as the
 * loop plays, with the step number and a one-word name under each. [current] is 0..2, or 3 when
 * every step is done; the bars read [time] in the draw phase so they do not recompose per frame.
 */
@Composable
internal fun ConnectStepTrack(time: () -> Float, current: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        TrackLabels.forEachIndexed { index, label ->
            val state = when {
                index < current -> TrackState.Done
                index == current -> TrackState.Active
                else -> TrackState.Upcoming
            }
            TrackSegment(index, label, state, time, Modifier.weight(1f))
        }
    }
}

private enum class TrackState { Done, Active, Upcoming }

@Composable
private fun TrackSegment(index: Int, label: String, state: TrackState, time: () -> Float, modifier: Modifier) {
    val numberColor by animateColorAsState(
        targetValue = if (state == TrackState.Upcoming) TextDim else Gold,
        animationSpec = tween(400),
        label = "track-number",
    )
    val labelColor by animateColorAsState(
        targetValue = when (state) {
            TrackState.Active -> TextPrimary
            TrackState.Done -> TextMuted
            TrackState.Upcoming -> TextDim
        },
        animationSpec = tween(400),
        label = "track-label",
    )
    Column(modifier = modifier) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .graphicsLayer()
                .drawBehind {
                    val radius = CornerRadius(size.height / 2)
                    drawRoundRect(Border, cornerRadius = radius)
                    val fill = ConnectTimeline.stepFill(time(), index)
                    if (fill > 0f) {
                        drawRoundRect(Gold, Offset.Zero, Size(size.width * fill, size.height), radius)
                    }
                },
        )
        Spacer(Modifier.height(7.dp))
        Row {
            Text(
                text = "0${index + 1}",
                fontFamily = MonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.5.sp,
                letterSpacing = 0.6.sp,
                color = numberColor,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = MonoFamily,
                fontSize = 9.5.sp,
                letterSpacing = 1.4.sp,
                color = labelColor,
                maxLines = 2,
            )
        }
    }
}
