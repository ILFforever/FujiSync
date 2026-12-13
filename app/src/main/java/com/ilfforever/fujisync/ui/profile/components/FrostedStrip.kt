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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.ThemeState
import kotlin.random.Random

private val BlurRadius = 40.dp
private const val GrainSeed = 11
private const val GrainDots = 260

/**
 * A frosted-glass bar along the bottom edge of a photo card. It runs the full width of the card
 * with a straight top edge; the card's own rounded clip gives it the rounded bottom corners.
 * It redraws [photo] heavily blurred behind itself, then adds a milky matte tint, fine grain and a
 * faint top edge. Below Android 12 the blur is skipped and only the tint remains.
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
    // Frost, not glass: a heavy blur under a milky, matte tint with fine grain and a soft edge.
    // Dark uses a smoked tint so the white text keeps its contrast over the blurred lens.
    val tint = if (light) Color(0xFFF6F2EC).copy(alpha = 0.82f) else Color(0xFF0B0A09).copy(alpha = 0.58f)
    val edge = if (light) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.10f)
    val grain = if (light) Color.Black.copy(alpha = 0.035f) else Color.White.copy(alpha = 0.035f)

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
            modifier = Modifier.matchParentSize().drawBehind {
                val random = Random(GrainSeed)
                repeat(GrainDots) {
                    drawCircle(
                        color = grain,
                        radius = 0.5.dp.toPx(),
                        center = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height),
                    )
                }
            },
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(edge).align(Alignment.TopStart))
        content()
    }
}
