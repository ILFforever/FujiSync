package com.ilfforever.fujisync.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.components.BrandMark
import com.ilfforever.fujisync.ui.components.BrandTitle
import com.ilfforever.fujisync.ui.theme.Bg
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val INTRO_MS = 450
// The name shows on its own first; the gold full stop arrives at DOT_AT_MS after launch.
private const val DOT_AT_MS = 900L
private const val DOT_MS = 200
private const val HOLD_AFTER_DOT_MS = 250L
private const val MOVE_MS = 600
private const val VEIL_DELAY_MS = 120L

private val ArriveEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val TravelEasing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

private val StartMarkSize = 56.dp
private val NameGap = 22.dp

/**
 * Launch splash, flat: the mark and "FujiSync." appear on the plain background, then the mark
 * flies to the top bar and the name lands on the page's title while the page shows through.
 * It draws over the app, which is already laid out underneath, and calls [onComplete] once the
 * real mark and name have taken over.
 */
@Composable
fun SplashScreen(
    handoff: SplashHandoff,
    onComplete: () -> Unit,
    /** False until the page under the splash knows whether it is the terms page or the app. */
    ready: Boolean = true,
) {
    val latestReady by rememberUpdatedState(ready)
    val intro = remember { Animatable(0f) }
    val travel = remember { Animatable(0f) }
    val veil = remember { Animatable(1f) }
    val dot = remember { Animatable(0f) }
    var markTarget by remember { mutableStateOf<Rect?>(null) }
    var titleTarget by remember { mutableStateOf<Rect?>(null) }
    var nameSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(Unit) {
        intro.animateTo(1f, tween(INTRO_MS, easing = ArriveEasing))
        delay(DOT_AT_MS - INTRO_MS)
        dot.animateTo(1f, tween(DOT_MS, easing = ArriveEasing))
        delay(HOLD_AFTER_DOT_MS)
        // On a slow start, wait for settings so the name lands on the page that stays, then give
        // that page one frame to lay out and report where its title is.
        if (!latestReady) {
            snapshotFlow { latestReady }.first { it }
            withFrameNanos { }
        }
        markTarget = handoff.target(SplashSlot.Mark)
        titleTarget = handoff.target(SplashSlot.Title)
        coroutineScope {
            launch { travel.animateTo(1f, tween(MOVE_MS, easing = TravelEasing)) }
            launch {
                delay(VEIL_DELAY_MS)
                veil.animateTo(0f, tween(MOVE_MS - VEIL_DELAY_MS.toInt(), easing = LinearOutSlowInEasing))
            }
        }
        handoff.revealed = true
        delay(REVEAL_MS.toLong())
        onComplete()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            // Nothing underneath takes a tap until the splash is gone.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            },
    ) {
        val density = LocalDensity.current
        val widthPx = constraints.maxWidth.toFloat()
        val markStartPx = with(density) { StartMarkSize.toPx() }
        val centerY = constraints.maxHeight * 0.42f
        val markStart = Rect(
            Offset(widthPx / 2f - markStartPx / 2f, centerY - markStartPx / 2f),
            Size(markStartPx, markStartPx),
        )
        val nameStart = Offset(
            widthPx / 2f - nameSize.width / 2f,
            markStart.bottom + with(density) { NameGap.toPx() },
        )
        val t = travel.value
        val shown = intro.value

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = veil.value }
                .background(Bg),
        )

        val markRect = markTarget?.let { lerpRect(markStart, it, t) } ?: markStart
        BrandMark(
            size = with(density) { markRect.width.toDp() },
            modifier = Modifier
                .offset { IntOffset(markRect.left.roundToInt(), markRect.top.roundToInt()) }
                .graphicsLayer {
                    val grow = 0.86f + 0.14f * shown
                    scaleX = grow
                    scaleY = grow
                    alpha = shown * (if (markTarget == null) veil.value else 1f)
                },
        )

        val nameIn = ((shown - 0.25f) / 0.75f).coerceIn(0f, 1f)
        val nameTopLeft = titleTarget?.let { lerpOffset(nameStart, it.topLeft, t) } ?: nameStart
        BrandTitle(
            dotAlpha = dot.value,
            modifier = Modifier
                .onSizeChanged { nameSize = it }
                .offset { IntOffset(nameTopLeft.x.roundToInt(), nameTopLeft.y.roundToInt()) }
                .graphicsLayer {
                    translationY = (1f - nameIn) * 12.dp.toPx()
                    alpha = nameIn * (if (titleTarget == null) veil.value else 1f)
                },
        )
    }
}

private fun lerp(from: Float, to: Float, t: Float) = from + (to - from) * t

private fun lerpOffset(from: Offset, to: Offset, t: Float) = Offset(lerp(from.x, to.x, t), lerp(from.y, to.y, t))

private fun lerpRect(from: Rect, to: Rect, t: Float) = Rect(
    lerp(from.left, to.left, t),
    lerp(from.top, to.top, t),
    lerp(from.right, to.right, t),
    lerp(from.bottom, to.bottom, t),
)
