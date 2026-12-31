package com.ilfforever.fujisync.ui.detail.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.camera.SlotWriteStage
import com.ilfforever.fujisync.ui.camera.SlotWriteState
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/** The shapes the button takes, in the order a write goes through them. */
private enum class ButtonShape { Button, Spinner, Tick, Panel }

/**
 * The page's main button, which turns into the result of its own write: it closes to a circle while
 * the recipe goes over, ends on a tick, or opens out into a panel when something went wrong.
 */
@Composable
internal fun WriteButton(
    label: String,
    enabled: Boolean,
    write: SlotWriteState?,
    onClick: () -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = when (write?.stage) {
        null -> ButtonShape.Button
        SlotWriteStage.Writing -> ButtonShape.Spinner
        SlotWriteStage.Written -> ButtonShape.Tick
        is SlotWriteStage.Refused, is SlotWriteStage.Failed -> ButtonShape.Panel
    }
    val outlined = shape == ButtonShape.Spinner || shape == ButtonShape.Panel
    val fill by animateColorAsState(
        targetValue = if (outlined || (shape == ButtonShape.Button && !enabled)) PanelHigh else Gold,
        animationSpec = tween(MORPH_MS),
        label = "fill",
    )
    val edge by animateColorAsState(if (outlined) BorderStrong else Color.Transparent, tween(MORPH_MS), label = "edge")
    val corner by animateDpAsState(
        targetValue = when (shape) {
            ButtonShape.Button -> 14.dp
            ButtonShape.Spinner, ButtonShape.Tick -> ButtonHeight / 2
            ButtonShape.Panel -> 28.dp
        },
        animationSpec = tween(MORPH_MS, easing = Settle),
        label = "corner",
    )
    val outline = RoundedCornerShape(corner)

    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
        val fullWidth = maxWidth
        AnimatedContent(
            // Only the shape is the key, so a changed label never replays the animation.
            targetState = shape,
            contentAlignment = Alignment.BottomCenter,
            transitionSpec = {
                fadeIn(tween(MORPH_MS / 2, delayMillis = MORPH_MS / 3)) togetherWith fadeOut(tween(MORPH_MS / 3)) using
                    SizeTransform(clip = true) { _, _ -> tween(MORPH_MS, easing = Settle) }
            },
            modifier = Modifier.clip(outline).background(fill).border(1.dp, edge, outline),
            label = "write button",
        ) { target ->
            when (target) {
                ButtonShape.Button -> Box(
                    modifier = Modifier
                        .width(fullWidth)
                        .heightIn(min = ButtonHeight)
                        .clickable(enabled = enabled && write == null, role = Role.Button, onClick = onClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label.uppercase(),
                        fontFamily = SansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        letterSpacing = 2.4.sp,
                        color = if (enabled) Bg else TextMuted,
                    )
                }

                ButtonShape.Spinner -> Box(Modifier.size(ButtonHeight), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Gold, strokeWidth = 2.dp)
                }

                ButtonShape.Tick -> Box(Modifier.size(ButtonHeight), contentAlignment = Alignment.Center) {
                    Icon(IconCheck, contentDescription = null, tint = Bg, modifier = Modifier.size(28.dp))
                }

                ButtonShape.Panel -> WriteProblemPanel(
                    write = write,
                    onRetry = onRetry,
                    onDismiss = onDismiss,
                    modifier = Modifier.width(fullWidth),
                )
            }
        }
    }
}

private val ButtonHeight = 52.dp
private const val MORPH_MS = 420

/** Quick to leave, slow to arrive, with no bounce. */
private val Settle = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
