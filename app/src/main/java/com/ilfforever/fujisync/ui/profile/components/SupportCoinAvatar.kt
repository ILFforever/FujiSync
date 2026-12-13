package com.ilfforever.fujisync.ui.profile.components

import android.animation.ValueAnimator
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.R
import com.ilfforever.fujisync.ui.components.IconCoffee
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold

private const val CycleMillis = 5000

/** The spin takes the last 45% of each cycle; the coin rests face-up the rest of the time. */
private const val SpinStart = 0.55f
private val SpinEasing = CubicBezierEasing(0.6f, 0f, 0.3f, 1f)

private val CoinBackLight = Color(0xFFE2BC7A)
private val CoinBackDark = Color(0xFF8E6A31)

/**
 * The developer's GitHub picture as a gold-rimmed coin. Every few seconds it turns over once,
 * showing a gold back with a coffee cup, while a soft band of light slides across the face.
 * Stays still when the phone has animations turned off.
 */
@Composable
internal fun SupportCoinAvatar(diameter: Dp = 168.dp, modifier: Modifier = Modifier) {
    val motionEnabled = remember { ValueAnimator.areAnimatorsEnabled() }
    val cycle by rememberInfiniteTransition(label = "coin").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(CycleMillis, easing = LinearEasing), RepeatMode.Restart),
        label = "coin-phase",
    )
    val phase = if (motionEnabled) cycle else 0f
    val spin = if (phase < SpinStart) 0f else SpinEasing.transform((phase - SpinStart) / (1f - SpinStart))
    val angle = 360f * spin
    val showBack = angle > 90f && angle < 270f

    Box(
        modifier = modifier
            .size(diameter)
            .graphicsLayer {
                rotationZ = -4f
                rotationY = angle
                cameraDistance = 14f * density
            }
            .clip(CircleShape)
            .border(2.dp, Gold, CircleShape)
            .drawWithContent {
                drawContent()
                // A diagonal band of light that crosses the coin while it turns.
                val d = diameter.toPx()
                val travel = d * 2.4f
                val start = -d * 1.2f + travel * spin
                drawRect(
                    brush = Brush.linearGradient(
                        0f to Color.Transparent,
                        0.45f to Color.White.copy(alpha = 0f),
                        0.5f to Color.White.copy(alpha = 0.32f),
                        0.55f to Color.White.copy(alpha = 0f),
                        1f to Color.Transparent,
                        start = Offset(start, start),
                        end = Offset(start + d, start + d),
                    ),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        if (showBack) {
            // Mirrored so the cup reads the right way round once the coin has turned.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { scaleX = -1f }
                    .background(Brush.radialGradient(listOf(CoinBackLight, Gold, CoinBackDark))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(IconCoffee, contentDescription = null, tint = Bg, modifier = Modifier.size(diameter * 0.36f))
            }
        } else {
            Image(
                painter = painterResource(R.drawable.developer_github_avatar),
                contentDescription = "ILFforever's GitHub picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(7.dp)
                    .clip(CircleShape),
            )
        }
    }
}
