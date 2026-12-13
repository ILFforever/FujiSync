package com.ilfforever.fujisync.ui.transfer.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.Animatable
import android.animation.ValueAnimator
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.Gold
import kotlin.math.abs

// The screenshot is a picture of another app's image, so it keeps its own dark tones in every theme.
private val ShotFill = Color(0xFF14110E)
private val ShotEdge = Color(0xFF2E2924)
private val ShotCell = Color(0xFF221E19)
private val ShotInk = Color(0xFFE9DEC9)
private val ShotSky = Color(0xFF8A6A3E)
private val ShotGround = Color(0xFF2B2117)

private const val SWEEP_MS = 3600
private const val SWEEP_FROM = 0.08f
private const val SWEEP_TO = 0.92f
private const val FADE_START = 0.86f

private val ArtWidth = 84.dp
private val ArtHeight = 132.dp

/**
 * Hero art for "Scan a screenshot": a recipe screenshot (photo, title, settings grid) with
 * bracket corners and a gold scan line that sweeps down and back up once, then fades away. With
 * system animations off the line never shows.
 */
@Composable
internal fun ScreenshotScanArt(modifier: Modifier = Modifier) {
    val animate = remember { ValueAnimator.areAnimatorsEnabled() }
    // Down, then back up, then the line is gone. Without animations it never appears.
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (animate) progress.animateTo(1f, tween(SWEEP_MS, easing = LinearEasing))
    }
    Box(modifier = modifier.size(ArtWidth, ArtHeight)) {
        Canvas(modifier = Modifier.size(ArtWidth, ArtHeight)) {
            val inset = 8.dp.toPx()
            val shot = Size(size.width - inset * 2, size.height - inset * 2)
            val origin = Offset(inset, inset)
            drawShot(origin, shot)
            val p = progress.value
            if (p < 1f) {
                val fade = 1f - ((p - FADE_START) / (1f - FADE_START)).coerceIn(0f, 1f)
                // Triangle wave: 0 -> 1 -> 0, each leg eased so the line slows at both turns.
                val leg = FastOutSlowInEasing.transform(1f - abs(2f * p - 1f))
                drawScanLine(origin, shot, SWEEP_FROM + (SWEEP_TO - SWEEP_FROM) * leg, fade)
            }
            drawBrackets(Offset.Zero, size, length = 12.dp)
        }
    }
}

private fun DrawScope.drawShot(origin: Offset, shot: Size) {
    val radius = CornerRadius(8.dp.toPx())
    drawRoundRect(ShotFill, origin, shot, radius)
    drawRoundRect(ShotEdge, origin, shot, radius, style = Stroke(1.dp.toPx()))

    val pad = 5.dp.toPx()
    val photoTop = origin.y + pad
    val photoHeight = shot.height * 0.40f
    val photoLeft = origin.x + pad
    val photoWidth = shot.width - pad * 2
    // Photo: warm sky over a dark ground, with a low sun.
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(ShotSky, ShotGround), startY = photoTop, endY = photoTop + photoHeight),
        topLeft = Offset(photoLeft, photoTop),
        size = Size(photoWidth, photoHeight),
        cornerRadius = CornerRadius(4.dp.toPx()),
    )
    drawCircle(
        color = ShotInk.copy(alpha = 0.85f),
        radius = 5.dp.toPx(),
        center = Offset(photoLeft + photoWidth * 0.68f, photoTop + photoHeight * 0.58f),
    )

    // Title bars.
    val titleTop = photoTop + photoHeight + 6.dp.toPx()
    drawRoundRect(ShotInk.copy(alpha = 0.9f), Offset(photoLeft, titleTop), Size(photoWidth * 0.62f, 4.dp.toPx()), CornerRadius(2.dp.toPx()))
    drawRoundRect(ShotInk.copy(alpha = 0.35f), Offset(photoLeft, titleTop + 7.dp.toPx()), Size(photoWidth * 0.84f, 2.5.dp.toPx()), CornerRadius(1.dp.toPx()))

    // Settings grid, 2 x 2. The top row is already "read" and lit gold.
    val gridTop = titleTop + 17.dp.toPx()
    val gap = 3.dp.toPx()
    val cellWidth = (photoWidth - gap) / 2
    val cellHeight = 13.dp.toPx()
    for (row in 0..1) {
        for (col in 0..1) {
            val left = photoLeft + col * (cellWidth + gap)
            val top = gridTop + row * (cellHeight + gap)
            val read = row == 0
            drawRoundRect(if (read) Gold.copy(alpha = 0.22f) else ShotCell, Offset(left, top), Size(cellWidth, cellHeight), CornerRadius(3.dp.toPx()))
            if (read) {
                drawRoundRect(Gold.copy(alpha = 0.7f), Offset(left, top), Size(cellWidth, cellHeight), CornerRadius(3.dp.toPx()), style = Stroke(0.8.dp.toPx()))
            }
            drawRoundRect(
                color = ShotInk.copy(alpha = if (read) 0.9f else 0.4f),
                topLeft = Offset(left + 4.dp.toPx(), top + cellHeight - 5.dp.toPx()),
                size = Size(cellWidth * 0.45f, 2.5.dp.toPx()),
                cornerRadius = CornerRadius(1.dp.toPx()),
            )
        }
    }
}

private fun DrawScope.drawScanLine(origin: Offset, shot: Size, progress: Float, alpha: Float) {
    val y = origin.y + shot.height * progress
    val glow = 22.dp.toPx()
    drawRect(
        brush = Brush.verticalGradient(listOf(Color.Transparent, Gold.copy(alpha = 0.28f * alpha)), startY = y - glow, endY = y),
        topLeft = Offset(origin.x, y - glow),
        size = Size(shot.width, glow),
    )
    drawLine(Gold.copy(alpha = alpha), Offset(origin.x - 2.dp.toPx(), y), Offset(origin.x + shot.width + 2.dp.toPx(), y), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
}

private fun DrawScope.drawBrackets(origin: Offset, area: Size, length: Dp) {
    val l = length.toPx()
    val stroke = 2.dp.toPx()
    val half = stroke / 2
    val left = origin.x + half
    val top = origin.y + half
    val right = origin.x + area.width - half
    val bottom = origin.y + area.height - half
    fun corner(cx: Float, cy: Float, dx: Float, dy: Float) {
        drawLine(Gold, Offset(cx, cy), Offset(cx + dx * l, cy), stroke, StrokeCap.Round)
        drawLine(Gold, Offset(cx, cy), Offset(cx, cy + dy * l), stroke, StrokeCap.Round)
    }
    corner(left, top, 1f, 1f)
    corner(right, top, -1f, 1f)
    corner(left, bottom, 1f, -1f)
    corner(right, bottom, -1f, -1f)
}
