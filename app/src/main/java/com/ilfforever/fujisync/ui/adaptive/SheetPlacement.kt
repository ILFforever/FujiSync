package com.ilfforever.fujisync.ui.adaptive

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Where a sheet sits. Phones always use [Bottom]. On tablets a short choice becomes a
 * centred [Dialog], and a panel you work in while watching the page (filters) slides in
 * from the right as a [Side] sheet. A bottom sheet stretched across a tablet reads as a
 * second screen rather than a sheet.
 */
enum class SheetPlacement { Bottom, Dialog, Side }

/** [tablet] on Medium and up, [SheetPlacement.Bottom] on phones. */
@Composable
fun sheetPlacement(tablet: SheetPlacement): SheetPlacement =
    if (LocalWindowWidthClass.current.isTablet) tablet else SheetPlacement.Bottom

/** Alignment of the sheet inside its full-screen scrim. */
val SheetPlacement.alignment: Alignment
    get() = when (this) {
        SheetPlacement.Bottom -> Alignment.BottomCenter
        SheetPlacement.Dialog -> Alignment.Center
        SheetPlacement.Side -> Alignment.CenterEnd
    }

/** Rounds only the edges that face the page: top for a bottom sheet, left for a side sheet. */
fun SheetPlacement.shape(radius: Dp): Shape = when (this) {
    SheetPlacement.Bottom -> RoundedCornerShape(topStart = radius, topEnd = radius)
    SheetPlacement.Dialog -> RoundedCornerShape(radius)
    SheetPlacement.Side -> RoundedCornerShape(topStart = radius, bottomStart = radius)
}

/**
 * Sizes the sheet: full width at the bottom, a capped card in the middle, a fixed-width
 * full-height column at the side. Replaces the sheet's own `fillMaxWidth()`.
 */
fun Modifier.sheetFrame(
    placement: SheetPlacement,
    dialogWidth: Dp = 520.dp,
    sideWidth: Dp = 400.dp,
): Modifier = when (placement) {
    SheetPlacement.Bottom -> fillMaxWidth()
    SheetPlacement.Dialog -> padding(24.dp).fillMaxWidth().widthIn(max = dialogWidth)
    SheetPlacement.Side -> width(sideWidth).fillMaxHeight()
}

/** Entry motion that matches the placement: up from below, a small scale, or in from the right. */
fun SheetPlacement.enter(): EnterTransition = when (this) {
    SheetPlacement.Bottom -> fadeIn(tween(150, easing = FastOutSlowInEasing)) +
        slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 3 }
    SheetPlacement.Dialog -> fadeIn(tween(160, easing = FastOutSlowInEasing)) +
        scaleIn(tween(220, easing = FastOutSlowInEasing), initialScale = 0.96f)
    SheetPlacement.Side -> fadeIn(tween(150, easing = FastOutSlowInEasing)) +
        slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 2 }
}

/** Exit motion paired with [enter]. */
fun SheetPlacement.exit(): ExitTransition = when (this) {
    SheetPlacement.Bottom -> fadeOut(tween(105, easing = FastOutSlowInEasing)) +
        slideOutVertically(tween(180, easing = FastOutSlowInEasing)) { it / 4 }
    SheetPlacement.Dialog -> fadeOut(tween(110, easing = FastOutSlowInEasing)) +
        scaleOut(tween(150, easing = FastOutSlowInEasing), targetScale = 0.97f)
    SheetPlacement.Side -> fadeOut(tween(105, easing = FastOutSlowInEasing)) +
        slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { it / 2 }
}
