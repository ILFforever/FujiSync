package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconInfo
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary
import kotlinx.coroutines.delay

private const val VISIBLE_MS = 5000L
private const val EXIT_MS = 400L
private val ErrorRose = Color(0xFFC0707D)
private val NoticeShape = RoundedCornerShape(12.dp)

/**
 * A quiet error card for the scan area: lifted panel, hairline rose edge, small icon,
 * message in the normal text colour. It floats just above whatever it is placed beside and
 * takes no layout height, so the button it sits over never moves. It fades out by itself
 * after a few seconds.
 */
@Composable
internal fun ScanErrorNotice(
    message: String,
    onFaded: () -> Unit,
    modifier: Modifier = Modifier,
    visibleMs: Long = VISIBLE_MS,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(message) {
        visible = true
        delay(visibleMs)
        visible = false
        delay(EXIT_MS)
        onFaded()
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 3 },
        exit = fadeOut() + slideOutVertically { it / 3 },
    ) {
        Row(
            modifier = modifier
                .floatAbove(gap = 10.dp)
                .fillMaxWidth()
                .background(PanelLow, NoticeShape)
                .border(1.dp, ErrorRose.copy(alpha = 0.28f), NoticeShape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                IconInfo,
                contentDescription = null,
                tint = ErrorRose,
                modifier = Modifier.padding(top = 1.dp).size(16.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextPrimary.copy(alpha = 0.88f),
            )
        }
    }
}

/** Places the content directly above its slot and reports zero height, so nothing shifts. */
private fun Modifier.floatAbove(gap: androidx.compose.ui.unit.Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, 0) { placeable.place(0, -placeable.height - gap.roundToPx()) }
}
