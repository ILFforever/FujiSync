package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.monitor.ProcessedFrame
import com.ilfforever.fujisync.ui.theme.Gold
import kotlin.math.cos
import kotlin.math.sin

private val PanelScrim = Color.Black.copy(alpha = 0.6f)
private val ScopeFill = Color.White.copy(alpha = 0.7f)
private val ScopeGuide = Color.White.copy(alpha = 0.18f)

/**
 * The histogram, waveform, RGB parade or vectorscope for the frame on screen, in a small dark
 * panel over a corner of the picture. The vectorscope gets a square panel. Draws nothing when no
 * scope is on.
 */
@Composable
internal fun MonitorScopePanel(frame: ProcessedFrame?, width: Dp, modifier: Modifier = Modifier) {
    val histogram = frame?.histogram
    val waveform = frame?.waveform
    val vectorscope = frame?.vectorscope
    val parade = frame?.parade
    // The waveform and the RGB parade draw the same way: a picture of dots over 25 percent lines.
    val trace = waveform ?: parade
    if (histogram == null && trace == null && vectorscope == null) return
    // The vectorscope is round, so it gets a square the height of the other scopes' panel, a bit larger.
    val panelHeight = if (vectorscope != null) width * 0.62f else width / 2
    val panelWidth = if (vectorscope != null) panelHeight else width
    Box(
        modifier = modifier
            .size(panelWidth, panelHeight)
            .clip(RoundedCornerShape(6.dp))
            .background(PanelScrim)
            .padding(4.dp),
    ) {
        if (vectorscope != null) {
            val image = remember(vectorscope) { vectorscope.asImageBitmap() }
            VectorscopeGraticule()
            Image(
                bitmap = image,
                contentDescription = "Vectorscope",
                contentScale = ContentScale.FillBounds,
                filterQuality = FilterQuality.Low,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (trace != null) {
            val image = remember(trace) { trace.asImageBitmap() }
            Image(
                bitmap = image,
                contentDescription = if (waveform != null) "Waveform" else "RGB parade",
                contentScale = ContentScale.FillBounds,
                filterQuality = FilterQuality.Low,
                modifier = Modifier.fillMaxSize(),
            )
            ScopeGrid()
        } else if (histogram != null) {
            Histogram(histogram)
        }
    }
}

@Composable
private fun Histogram(bins: IntArray) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Scale to the tallest bin away from the ends, so a clipped spike does not flatten the rest.
        val peak = bins.slice(2..253).maxOrNull()?.coerceAtLeast(1) ?: 1
        val path = Path().apply {
            moveTo(0f, size.height)
            bins.forEachIndexed { i, count ->
                val x = size.width * i / 255f
                val y = size.height * (1f - (count.toFloat() / peak).coerceAtMost(1f))
                lineTo(x, y)
            }
            lineTo(size.width, size.height)
            close()
        }
        for (q in 1..3) {
            val x = size.width * q / 4f
            drawLine(ScopeGuide, Offset(x, 0f), Offset(x, size.height), 1f)
        }
        drawPath(path, ScopeFill)
    }
}

/** Lines at 25, 50 and 75 percent brightness behind the waveform. */
@Composable
private fun ScopeGrid() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        for (q in 1..3) {
            val y = size.height * q / 4f
            drawLine(ScopeGuide, Offset(0f, y), Offset(size.width, y), 1f)
        }
    }
}

/**
 * Rings at 75 and 100 percent saturation, a cross through the middle, and the skin tone line,
 * which most faces fall along whatever their tone (123 degrees, up and to the left).
 */
@Composable
private fun VectorscopeGraticule() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        drawCircle(ScopeGuide, radius = r, center = c, style = Stroke(1f))
        drawCircle(ScopeGuide, radius = r * 0.75f, center = c, style = Stroke(1f))
        drawLine(ScopeGuide, Offset(c.x - r, c.y), Offset(c.x + r, c.y), 1f)
        drawLine(ScopeGuide, Offset(c.x, c.y - r), Offset(c.x, c.y + r), 1f)
        val angle = Math.toRadians(SKIN_TONE_DEGREES).toFloat()
        val end = Offset(c.x + r * cos(angle), c.y - r * sin(angle))
        drawLine(Gold.copy(alpha = 0.7f), c, end, 1.5f)
    }
}

private const val SKIN_TONE_DEGREES = 123.0
