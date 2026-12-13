package com.ilfforever.fujisync.ui.disclaimer.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * One disclaimer point as a plain row: title and one-line summary, with a chevron. When [open],
 * the full wording opens under it. Rows after the first draw a hairline above themselves.
 */
@Composable
internal fun DisclaimerRow(
    section: DisclaimerSection,
    open: Boolean,
    isFirst: Boolean,
    onClick: () -> Unit,
) {
    val chevronTurn by animateFloatAsState(
        targetValue = if (open) 90f else 0f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "disclaimer-chevron",
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!isFirst) {
            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Border),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = if (open) "Hide full text" else "Read full text", onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = section.title,
                        fontFamily = SansFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = TextPrimary,
                    )
                    Text(
                        text = section.summary,
                        fontFamily = SansFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = if (open) TextPrimary else TextMuted,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Icon(
                    imageVector = IconChevronRight,
                    contentDescription = null,
                    tint = TextDim,
                    modifier = Modifier.size(16.dp).rotate(chevronTurn),
                )
            }
            AnimatedVisibility(
                visible = open,
                enter = fadeIn(tween(150)) + expandVertically(tween(200, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(100)) + shrinkVertically(tween(160, easing = FastOutSlowInEasing)),
            ) {
                Text(
                    text = section.body,
                    fontFamily = SansFamily,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
    }
}
