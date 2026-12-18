package com.ilfforever.fujisync.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Full-screen wait shown while the app reads a photo, a screenshot or a QR code.
 * A thin gold line runs along a meter under the words, like a light meter
 * settling. Swallows every touch so nothing behind it can be pressed.
 */
@Composable
internal fun ReadingScreen(
    label: String,
    title: String,
    line: String,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Final).changes.forEach {
                            if (!it.isConsumed) it.consume()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            SectionLabel(text = label)
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.2).sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = line,
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(22.dp))
            ReadingMeter()
        }
    }
}

/** The meter: a hairline track that a gold segment fills, then leaves, from left to right. */
@Composable
private fun ReadingMeter() {
    val transition = rememberInfiniteTransition(label = "reading-meter")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = CubicBezierEasing(0.45f, 0f, 0.55f, 1f)),
            repeatMode = RepeatMode.Restart,
        ),
        label = "meter-fill",
    )
    val track = Border
    val tick = BorderStrong
    val gold = Gold

    Canvas(modifier = Modifier.size(width = 220.dp, height = 16.dp)) {
        val trackH = 2.dp.toPx()
        val w = size.width

        // Track
        drawRect(color = track, topLeft = Offset(0f, 0f), size = Size(w, trackH))

        // Gold segment: grows from the left edge, then its tail follows it out to the right.
        val start = if (progress < 0.5f) 0f else (progress - 0.5f) * 2f
        val end = if (progress < 0.5f) progress * 2f else 1f
        if (end > start) {
            drawRect(
                color = gold,
                topLeft = Offset(w * start, 0f),
                size = Size(w * (end - start), trackH),
            )
        }

        // Ticks under the track: eleven marks, longer at the ends and the middle.
        val tickTop = trackH + 6.dp.toPx()
        val tickW = 1.dp.toPx()
        for (i in 0..10) {
            val x = (w - tickW) * i / 10f
            val h = (if (i % 5 == 0) 7.dp else 4.dp).toPx()
            drawRect(
                color = tick,
                topLeft = Offset(x, tickTop),
                size = Size(tickW, h),
            )
        }
    }
}
