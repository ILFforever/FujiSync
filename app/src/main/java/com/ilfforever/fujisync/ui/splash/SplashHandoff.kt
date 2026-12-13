package com.ilfforever.fujisync.ui.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.toSize

/** The two things the splash screen carries onto the first page: the mark and the name. */
enum class SplashSlot { Mark, Title }

/**
 * Where the splash screen should land. Screens report the spot for the mark and the name with
 * [splashTarget]; while the splash runs those spots stay hidden, so only the moving copy shows.
 * When two screens report the same slot (the terms page over the welcome card), the higher
 * priority wins.
 */
@Stable
class SplashHandoff(revealed: Boolean = false) {
    private val targets = mutableStateMapOf<Pair<SplashSlot, Int>, Rect>()

    /** True once the splash has handed over and the real mark and name should show. */
    var revealed by mutableStateOf(revealed)

    fun report(slot: SplashSlot, priority: Int, bounds: Rect) {
        targets[slot to priority] = bounds
    }

    fun clear(slot: SplashSlot, priority: Int) {
        targets.remove(slot to priority)
    }

    /** The spot to land [slot] on, in root coordinates, or null when nothing on screen has one. */
    fun target(slot: SplashSlot): Rect? =
        targets.entries.filter { it.key.first == slot }.maxByOrNull { it.key.second }?.value
}

val LocalSplashHandoff = staticCompositionLocalOf<SplashHandoff?> { null }

/** Reports this element as the landing spot for [slot] and hides it until the splash hands over. */
fun Modifier.splashTarget(slot: SplashSlot, priority: Int = 0): Modifier = composed {
    val handoff = LocalSplashHandoff.current ?: return@composed Modifier
    DisposableEffect(handoff, slot, priority) {
        onDispose { handoff.clear(slot, priority) }
    }
    Modifier
        .onGloballyPositioned { coords ->
            handoff.report(slot, priority, Rect(coords.positionInRoot(), coords.size.toSize()))
        }
        .graphicsLayer { alpha = if (handoff.revealed) 1f else 0f }
}

/** Hides this element during the splash and fades it in once the splash hands over. */
fun Modifier.splashReveal(): Modifier = composed {
    val handoff = LocalSplashHandoff.current ?: return@composed Modifier
    val alpha by animateFloatAsState(
        targetValue = if (handoff.revealed) 1f else 0f,
        animationSpec = tween(REVEAL_MS),
        label = "splash-reveal",
    )
    Modifier.graphicsLayer { this.alpha = alpha }
}

internal const val REVEAL_MS = 260
