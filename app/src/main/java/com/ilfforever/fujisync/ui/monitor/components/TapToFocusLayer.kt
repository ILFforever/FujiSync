package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.Gold
import kotlinx.coroutines.delay

/**
 * A clear layer over the tether picture that turns a tap into a focus point. Taps on the
 * letterbox bars around a [frameWidth] by [frameHeight] picture drawn with ContentScale.Fit are
 * ignored; a tap inside it calls [onTapToFocus] with the point as 0 to 1 of the frame and shows a
 * gold square there for a moment.
 */
@Composable
internal fun TapToFocusLayer(
    frameWidth: Int,
    frameHeight: Int,
    onTapToFocus: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    LaunchedEffect(focusPoint) {
        if (focusPoint != null) {
            delay(1_400L)
            focusPoint = null
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(onTapToFocus, frameWidth, frameHeight) {
                detectTapGestures { tap ->
                    val bw = frameWidth.toFloat()
                    val bh = frameHeight.toFloat()
                    val cw = size.width.toFloat()
                    val ch = size.height.toFloat()
                    if (bw <= 0f || bh <= 0f || cw <= 0f || ch <= 0f) return@detectTapGestures
                    val scale = minOf(cw / bw, ch / bh)
                    val drawnW = bw * scale
                    val drawnH = bh * scale
                    val nx = (tap.x - (cw - drawnW) / 2f) / drawnW
                    val ny = (tap.y - (ch - drawnH) / 2f) / drawnH
                    if (nx in 0f..1f && ny in 0f..1f) {
                        focusPoint = tap
                        onTapToFocus(nx, ny)
                    }
                }
            },
    ) {
        focusPoint?.let { pt ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                val boxSize = 48.dp.toPx()
                drawRect(
                    color = Gold,
                    topLeft = Offset(pt.x - boxSize / 2f, pt.y - boxSize / 2f),
                    size = Size(boxSize, boxSize),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }
    }
}
