package com.ilfforever.fujisync.ui.monitor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.monitor.Desqueeze
import com.ilfforever.fujisync.data.monitor.ExposureAid
import com.ilfforever.fujisync.data.monitor.MonitorTools
import com.ilfforever.fujisync.data.monitor.ProcessedFrame
import com.ilfforever.fujisync.data.monitor.PunchIn
import com.ilfforever.fujisync.data.monitor.Scope
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.StateFlow

/**
 * The tether picture with the Monitor tools on it: the processed frame when a pixel tool is
 * on (the plain frame until the first one is ready), then the frame guide, then the scope in
 * the top right corner. The picture fills the viewport, which is already sized to the frame
 * with any desqueeze, so a desqueeze stretches it sideways. With [punchIn] on, the picture is
 * zoomed and a drag moves it; the guides step aside, since they describe the whole frame. With
 * [onTapToFocus], a tap on the picture moves the camera's focus point (given as 0 to 1 of the
 * picture area; the caller maps it through the punch-in). A saved [reference] frame shows over
 * the picture for shot matching, and a red border shows while the camera is [recording].
 */
@Composable
internal fun TetherPictureLayer(
    frames: StateFlow<Bitmap?>,
    processed: StateFlow<ProcessedFrame?>,
    tools: MonitorTools,
    punchIn: PunchIn,
    onPan: (Float, Float) -> Unit,
    onTapToFocus: ((Float, Float) -> Unit)? = null,
    reference: Bitmap? = null,
    recording: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val frame by frames.collectAsState()
    val done by processed.collectAsState()
    val shown = done?.picture?.takeIf { tools.touchesPixels } ?: frame
    val pan by rememberUpdatedState(onPan)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .pointerInput(punchIn.on) {
                if (!punchIn.on) return@pointerInput
                detectDragGestures { change, drag ->
                    change.consume()
                    pan(drag.x / size.width, drag.y / size.height)
                }
            },
    ) {
        val zoomed = Modifier.fillMaxSize().graphicsLayer {
            scaleX = punchIn.level
            scaleY = punchIn.level
            translationX = (0.5f - punchIn.centerX) * size.width * punchIn.level
            translationY = (0.5f - punchIn.centerY) * size.height * punchIn.level
        }
        if (shown != null) {
            val image = remember(shown) { shown.asImageBitmap() }
            Image(
                bitmap = image,
                contentDescription = "Live view from the camera",
                contentScale = ContentScale.FillBounds,
                modifier = zoomed,
            )
        }
        // The saved frame, laid over the live one at the chosen strength, zoomed with it.
        if (reference != null && tools.referenceOpacity > 0) {
            val image = remember(reference) { reference.asImageBitmap() }
            Image(
                bitmap = image,
                contentDescription = "Saved reference frame",
                contentScale = ContentScale.FillBounds,
                alpha = tools.referenceOpacity / 100f,
                modifier = zoomed,
            )
        }
        if (!punchIn.on) FrameGuideOverlay(guide = tools.guide, thirds = tools.thirds, safeArea = tools.safeArea)
        MonitorScopePanel(
            frame = done,
            width = (maxWidth * 0.34f).coerceIn(112.dp, 220.dp),
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
        )
        val size = frame
        if (onTapToFocus != null && size != null) {
            // The picture is stretched to the viewport, so the tap layer measures it the same way.
            TapToFocusLayer(
                frameWidth = (size.width * tools.desqueeze.factor).roundToInt(),
                frameHeight = size.height,
                onTapToFocus = onTapToFocus,
            )
        }
        // A tally: red round the picture while the camera records, to see from across the room.
        if (recording && tools.recordBorder) {
            Box(modifier = Modifier.fillMaxSize().border(4.dp, RecordRed))
        }
    }
}

/** The webcam picture with the only tools that need no pixels: the frame guide, grid and safe areas. */
@Composable
internal fun UvcPictureLayer(
    tools: MonitorTools,
    modifier: Modifier = Modifier,
    picture: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        picture()
        FrameGuideOverlay(guide = tools.guide, thirds = tools.thirds, safeArea = tools.safeArea)
    }
}

/** A short word for the tools in use, for the Monitor tools row. */
internal fun toolsSummary(tools: MonitorTools, pixelToolsAvailable: Boolean): String {
    val on = buildList {
        tools.guide.aspect?.let { add(tools.guide.label) }
        if (tools.thirds) add("Grid")
        if (tools.safeArea) add("Safe area")
        if (pixelToolsAvailable && tools.referenceOpacity > 0) add("Reference")
        if (tools.desqueeze != Desqueeze.Off) add("Desqueeze")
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
