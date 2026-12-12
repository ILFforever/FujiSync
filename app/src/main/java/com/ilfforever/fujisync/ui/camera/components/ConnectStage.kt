package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.PanelLow

/**
 * The scene: phone, cable and camera, filmed by a virtual camera that pushes in on each result
 * (the rear screen, the port, the prompt) and pulls back between them. Geometry, words, brushes
 * and the viewport are built once per size and theme; each frame only reads the clock, moves
 * the viewport and paints. Its own graphics layer keeps a frame from re-recording the page.
 */
@Composable
internal fun ConnectStage(time: () -> Float, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(184.dp)
            .graphicsLayer()
            .clipToBounds()
            .drawWithCache {
                val g = ConnectStageGeometry(size, this)
                val text = ConnectStageText(measurer, fontScale, g)
                val paints = ConnectStagePaints(g)
                val view = ConnectViewport()
                onDrawBehind {
                    val t = time()
                    view.update(t, g)
                    // Floor runs past the frame on all sides so no edge shows while panning.
                    drawRect(paints.floor, Offset(-size.width, 0f), Size(size.width * 3f, size.height))
                    translate(size.width / 2f - view.x, size.height / 2f - view.y) {
                        scale(view.zoom, view.zoom, pivot = Offset(view.x, view.y)) {
                            drawCable(g, paints, t)
                            drawPhone(g, paints, text, t)
                            drawCameraRear(g, paints, text, t)
                        }
                    }
                    val dip = ConnectTimeline.dip(t)
                    if (dip > 0f) drawRect(PanelLow.copy(alpha = dip))
                }
            },
    )
}
