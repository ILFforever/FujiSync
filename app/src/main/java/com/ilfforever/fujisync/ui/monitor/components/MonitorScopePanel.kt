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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.monitor.ProcessedFrame

private val PanelScrim = Color.Black.copy(alpha = 0.6f)
private val ScopeFill = Color.White.copy(alpha = 0.7f)
private val ScopeGuide = Color.White.copy(alpha = 0.18f)

/**
 * The histogram or waveform for the frame on screen, in a small dark panel over a corner of
 * the picture. Draws nothing when neither scope is on.
 */
@Composable
internal fun MonitorScopePanel(frame: ProcessedFrame?, width: Dp, modifier: Modifier = Modifier) {
    val histogram = frame?.histogram
    val waveform = frame?.waveform
    if (histogram == null && waveform == null) return
    Box(
        modifier = modifier
            .size(width, width / 2)
            .clip(RoundedCornerShape(6.dp))
            .background(PanelScrim)
            .padding(4.dp),
    ) {
        if (waveform != null) {
            val image = remember(waveform) { waveform.asImageBitmap() }
            Image(
                bitmap = image,
                contentDescription = "Waveform",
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
