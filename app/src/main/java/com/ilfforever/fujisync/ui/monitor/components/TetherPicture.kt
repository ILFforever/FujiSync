package com.ilfforever.fujisync.ui.monitor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.Gold
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow

/**
 * The tether picture: the latest live view JPEG from the camera, drawn as an image.
 * Tapping inside the rendered frame moves the camera's focus point and triggers AF.
 */
@Composable
internal fun TetherPicture(
    frames: StateFlow<Bitmap?>,
    onTapToFocus: ((Float, Float) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val frame by frames.collectAsState()
    val bitmap = frame ?: return
    val image = remember(bitmap) { bitmap.asImageBitmap() }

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
            .pointerInput(onTapToFocus, bitmap.width, bitmap.height) {
                if (onTapToFocus == null) return@pointerInput
                detectTapGestures { tap ->
                    val bw = bitmap.width.toFloat()
                    val bh = bitmap.height.toFloat()
                    val cw = size.width.toFloat()
                    val ch = size.height.toFloat()
                    if (bw <= 0f || bh <= 0f || cw <= 0f || ch <= 0f) return@detectTapGestures

                    // Match ContentScale.Fit bounds so taps on letterbox bars are ignored.
                    val scale = minOf(cw / bw, ch / bh)
                    val drawnW = bw * scale
                    val drawnH = bh * scale
                    val left = (cw - drawnW) / 2f
                    val top = (ch - drawnH) / 2f
                    val nx = (tap.x - left) / drawnW
                    val ny = (tap.y - top) / drawnH
                    if (nx in 0f..1f && ny in 0f..1f) {
                        focusPoint = tap
                        onTapToFocus(nx, ny)
                    }
                }
            },
    ) {
        Image(
            bitmap = image,
            contentDescription = "Live view from the camera",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
        focusPoint?.let { pt ->
            Canvas(modifier = Modifier.fillMaxSize()) {
                val boxSize = 48.dp.toPx()
                val stroke = 2.dp.toPx()
                drawRect(
                    color = Gold,
                    topLeft = Offset(pt.x - boxSize / 2f, pt.y - boxSize / 2f),
                    size = Size(boxSize, boxSize),
                    style = Stroke(width = stroke),
                )
            }
        }
    }
}
