package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted

private val MenuPath = listOf("SET UP", "CONNECTION SETTING", "5: USB RAW CONV.")

/**
 * One mono line under the stage naming what is on screen. During step 1 it is the camera menu
 * path, each part lighting as the highlight on the camera reaches it ([menuDepth] 0..3); the
 * other steps get a short plain line. [step] is 0..2, or 3 once all three are done.
 */
@Composable
internal fun ConnectCaption(step: Int, menuDepth: Int, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = step,
        transitionSpec = { fadeIn(tween(350, delayMillis = 120)) togetherWith fadeOut(tween(250)) },
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxWidth(),
        label = "connect-caption",
    ) { shown ->
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (shown) {
                0 -> MenuPathLine(menuDepth)
                1 -> CaptionText("USB-C DATA CABLE · PHONE TO CAMERA", TextMuted)
                2 -> CaptionText("TAP OK ON THE USB PROMPT", TextMuted)
                else -> CaptionText("CONNECTED · TAP SCAN USB CAMERA", Gold)
            }
        }
    }
}

@Composable
private fun MenuPathLine(depth: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        MenuPath.forEachIndexed { index, part ->
            val reached = index < depth
            val last = index == MenuPath.lastIndex
            val color by animateColorAsState(
                targetValue = when {
                    reached && last -> Gold
                    reached -> TextMuted
                    else -> TextDim.copy(alpha = 0.55f)
                },
                animationSpec = tween(300),
                label = "menu-path-part",
            )
            if (index > 0) CaptionText(" › ", TextDim)
            CaptionText(part, color, bold = reached && last)
        }
    }
}

@Composable
private fun CaptionText(text: String, color: Color, bold: Boolean = false) {
    Text(
        text = text,
        fontFamily = MonoFamily,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
        fontSize = 9.5.sp,
        letterSpacing = 0.8.sp,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
