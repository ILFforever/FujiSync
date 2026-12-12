package com.ilfforever.fujisync.ui.qr.components

import android.animation.ValueAnimator
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

private val FrameSide = 264.dp
private val FrameRadius = 28.dp
private val BracketLength = 38.dp
private val BracketStroke = 3.dp
private val GlowHeight = 44.dp
private val LiftAboveCentre = 24.dp

/**
 * The scan area: the camera picture dimmed everywhere except a rounded window, gold brackets
 * hugging the window's corners, and a slow gold line sweeping inside it. With system animations
 * off the line rests in the middle.
 */
@Composable
internal fun ScannerViewfinder(modifier: Modifier = Modifier) {
    val animate = remember { ValueAnimator.areAnimatorsEnabled() }
    val sweep = if (animate) {
        rememberInfiniteTransition(label = "qr-scan").animateFloat(
            initialValue = 0.05f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "qr-scan-sweep",
        ).value
    } else {
        0.5f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val side = FrameSide.toPx()
        val radius = FrameRadius.toPx()
        val window = Rect(
            left = (size.width - side) / 2f,
            top = (size.height - side) / 2f - LiftAboveCentre.toPx(),
            right = (size.width + side) / 2f,
            bottom = (size.height + side) / 2f - LiftAboveCentre.toPx(),
        )
        val windowShape = RoundRect(window, CornerRadius(radius))

        // Dim everything outside the window.
        val dim = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(Offset.Zero, size))
            addRoundRect(windowShape)
        }
        drawPath(dim, Color.Black.copy(alpha = 0.6f))

        // Scan line, kept inside the window.
        val inside = Path().apply { addRoundRect(windowShape) }
        clipPath(inside) {
            val y = window.top + side * sweep
            val glow = GlowHeight.toPx()
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, CameraGold.copy(alpha = 0.26f)), startY = y - glow, endY = y),
                topLeft = Offset(window.left, y - glow),
                size = Size(side, glow),
            )
            drawLine(CameraGold, Offset(window.left, y), Offset(window.right, y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }

        // Corner brackets that follow the window's rounded corners.
        val len = BracketLength.toPx()
        val stroke = Stroke(width = BracketStroke.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val l = window.left
        val t = window.top
        val r = window.right
        val b = window.bottom
        val d = radius * 2f
        val brackets = Path().apply {
            moveTo(l, t + len); lineTo(l, t + radius)
            arcTo(Rect(l, t, l + d, t + d), 180f, 90f, false); lineTo(l + len, t)
            moveTo(r - len, t); lineTo(r - radius, t)
            arcTo(Rect(r - d, t, r, t + d), 270f, 90f, false); lineTo(r, t + len)
            moveTo(r, b - len); lineTo(r, b - radius)
            arcTo(Rect(r - d, b - d, r, b), 0f, 90f, false); lineTo(r - len, b)
            moveTo(l + len, b); lineTo(l + radius, b)
            arcTo(Rect(l, b - d, l + d, b), 90f, 90f, false); lineTo(l, b - len)
        }
        drawPath(brackets, CameraGold, style = stroke)
    }
}
