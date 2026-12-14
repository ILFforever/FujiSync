package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted

private val MenuPath = listOf("SET UP", "CONNECTION SETTING", "5: USB RAW CONV.")

/**
 * One mono line (two at large font sizes) under the stage naming what is on screen. During step 1 it is the camera menu
 * path, each part lighting as the highlight on the camera reaches it ([menuDepth] 0..3); the
 * other steps get a short plain line. [phase] is ConnectTimeline.captionAt: step 3 has two
 * captions, one per tap.
 */
@Composable
internal fun ConnectCaption(phase: Int, menuDepth: Int, modifier: Modifier = Modifier) {
    // At large font sizes the menu path needs two lines; every caption then keeps two lines so
    // the panel does not change height (and push the page) as the steps change.
    val lines = if (LocalDensity.current.fontScale > 1.15f) 2 else 1
    AnimatedContent(
        targetState = phase,
        transitionSpec = { fadeIn(tween(350, delayMillis = 120)) togetherWith fadeOut(tween(250)) },
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth(),
        label = "connect-caption",
    ) { shown ->
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (shown) {
                0 -> MenuPathLine(menuDepth, lines)
                1 -> CaptionText("USB-C DATA CABLE · PHONE TO CAMERA", TextMuted, lines)
                2 -> CaptionText("IN FUJISYNC, TAP SCAN USB CAMERA", TextMuted, lines)
                3 -> CaptionText("TAP OK ON THE USB PROMPT", TextMuted, lines)
                else -> CaptionText("CONNECTED · READING CUSTOM SLOTS", Gold, lines)
            }
        }
    }
}

@Composable
private fun MenuPathLine(depth: Int, minLines: Int) {
    // One text, so at large font sizes it wraps between parts instead of cutting off the end.
    val colors = MenuPath.indices.map { index ->
        val reached = index < depth
        val last = index == MenuPath.lastIndex
        animateColorAsState(
            targetValue = when {
                reached && last -> Gold
                reached -> TextMuted
                else -> TextDim.copy(alpha = 0.55f)
            },
            animationSpec = tween(300),
            label = "menu-path-part",
        ).value
    }
    val separator = TextDim
    val path = buildAnnotatedString {
        MenuPath.forEachIndexed { index, part ->
            if (index > 0) withStyle(SpanStyle(color = separator)) { append(" › ") }
            val chosen = index == MenuPath.lastIndex && index < depth
            withStyle(SpanStyle(color = colors[index], fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal)) {
                // Non-breaking spaces keep each part whole when the line wraps.
                append(part.replace(' ', '\u00A0'))
            }
        }
    }
    Text(
        text = path,
        fontFamily = MonoFamily,
        fontSize = 9.5.sp,
        letterSpacing = 0.8.sp,
        textAlign = TextAlign.Center,
        minLines = minLines,
        maxLines = 2,
    )
}

@Composable
private fun CaptionText(text: String, color: Color, minLines: Int) {
    Text(
        text = text,
        fontFamily = MonoFamily,
        fontSize = 9.5.sp,
        letterSpacing = 0.8.sp,
        color = color,
        textAlign = TextAlign.Center,
        minLines = minLines,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}
