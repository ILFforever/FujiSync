package com.ilfforever.fujisync.ui.monitor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.monitor.ExposureAid
import com.ilfforever.fujisync.data.monitor.MonitorTools
import com.ilfforever.fujisync.data.monitor.ProcessedFrame
import com.ilfforever.fujisync.data.monitor.Scope
import kotlinx.coroutines.flow.StateFlow

/**
 * The tether picture with the Monitor tools on it: the processed frame when a pixel tool is
 * on (the plain frame until the first one is ready), then the frame guide, then the scope in
 * the top right corner. With [onTapToFocus], a tap on the picture moves the camera's focus point.
 */
@Composable
internal fun TetherPictureLayer(
    frames: StateFlow<Bitmap?>,
    processed: StateFlow<ProcessedFrame?>,
    tools: MonitorTools,
    onTapToFocus: ((Float, Float) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val frame by frames.collectAsState()
    val done by processed.collectAsState()
    val shown = done?.picture?.takeIf { tools.touchesPixels } ?: frame
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        if (shown != null) {
            val image = remember(shown) { shown.asImageBitmap() }
            Image(
                bitmap = image,
                contentDescription = "Live view from the camera",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
        FrameGuideOverlay(guide = tools.guide, thirds = tools.thirds)
        MonitorScopePanel(
            frame = done,
            width = (maxWidth * 0.34f).coerceIn(112.dp, 220.dp),
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        )
        val size = frame
        if (onTapToFocus != null && size != null) {
            TapToFocusLayer(frameWidth = size.width, frameHeight = size.height, onTapToFocus = onTapToFocus)
        }
    }
}

/** The webcam picture with the only tools that need no pixels: the frame guide and grid. */
@Composable
internal fun UvcPictureLayer(
    tools: MonitorTools,
    modifier: Modifier = Modifier,
    picture: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        picture()
        FrameGuideOverlay(guide = tools.guide, thirds = tools.thirds)
    }
}

/** A short word for the tools in use, for the Monitor tools row. */
internal fun toolsSummary(tools: MonitorTools, pixelToolsAvailable: Boolean): String {
    val on = buildList {
        tools.guide.aspect?.let { add(tools.guide.label) }
        if (tools.thirds) add("Grid")
        if (pixelToolsAvailable) {
            if (tools.exposure != ExposureAid.Off) add(tools.exposure.label)
            if (tools.scope != Scope.Off) add(tools.scope.label)
            if (tools.peaking) add("Peaking")
            if (tools.lut != null) add("LUT")
        }
    }
    return when (on.size) {
        0 -> "Off"
        1 -> on[0]
        2 -> "${on[0]} and ${on[1]}"
        else -> "${on.size} on"
    }
}
