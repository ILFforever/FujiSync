package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.ThemeState

private val BlurRadius = 22.dp

/**
 * A frosted-glass bar along the bottom edge of a photo card. It runs the full width of the card
 * with a straight top edge; the card's own rounded clip gives it the rounded bottom corners.
 * It redraws [photo] blurred behind itself, then adds a light tint, a top highlight line and a
 * soft sheen. Below Android 12 the blur is skipped and only the tint remains.
 *
 * Place it aligned to the bottom of a card that is [photoHeight] + [barHeight] tall.
 *
 * @param photoHeight height of the card's photo box, which starts at the card's top.
 * @param barHeight height of the glass bar.
 */
@Composable
internal fun FrostedStrip(
    photoHeight: Dp,
    barHeight: Dp,
    modifier: Modifier = Modifier,
    photo: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val light = ThemeState.palette.isLight
    val tint = if (light) Color.White.copy(alpha = 0.68f) else Color.White.copy(alpha = 0.075f)
    val edge = if (light) Color.White.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.16f)
    val sheen = if (light) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.07f)

    BoxWithConstraints(modifier = modifier.fillMaxWidth().height(barHeight).clipToBounds()) {
        // The same photo, lined up with the card behind the bar, then blurred.
        Box(
            modifier = Modifier
                .requiredWidth(maxWidth)
                .requiredHeight(photoHeight)
                .offset(y = -photoHeight)
                .blur(BlurRadius, BlurredEdgeTreatment.Unbounded),
            content = photo,
        )
        Box(modifier = Modifier.matchParentSize().background(tint))
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(listOf(sheen, Color.Transparent))),
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(edge).align(Alignment.TopStart))
        content()
    }
}
