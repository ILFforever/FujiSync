package com.ilfforever.fujisync.ui.library.components

import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import android.animation.ValueAnimator
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.model.LibraryGroupStyle
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * One folder in the Library's album list: square cover, name and recipe count, chevron.
 * Rows stack into one rounded panel, so the first and last round their outer corners and every
 * row after the first draws an inset divider. Tap opens the folder; press and hold opens its settings.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LibraryFolderRow(
    label: String,
    count: Int,
    style: LibraryGroupStyle,
    sims: List<String>,
    isFirst: Boolean,
    isLast: Boolean,
    entranceIndex: Int,
    entranceRun: Int,
    alreadyEntered: Boolean,
    onEntered: () -> Unit,
    onOpen: () -> Unit,
    onOpenEditor: () -> Unit,
    modifier: Modifier = Modifier,
    /** True for the folder whose recipes fill the right pane on wide tablets. */
    selected: Boolean = false,
) {
    val motionEnabled = ValueAnimator.areAnimatorsEnabled()
    var entered by remember(entranceRun) { mutableStateOf(!motionEnabled || alreadyEntered) }
    LaunchedEffect(entranceRun, motionEnabled, alreadyEntered) {
        if (!entered) {
            kotlinx.coroutines.delay((entranceIndex * 45L).coerceAtMost(220L))
            entered = true
        }
        onEntered()
    }
    val entrance by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "library-folder-row-entrance",
    )
    val corner = 16.dp
    val shape = RoundedCornerShape(
        topStart = if (isFirst) corner else 0.dp,
        topEnd = if (isFirst) corner else 0.dp,
        bottomStart = if (isLast) corner else 0.dp,
        bottomEnd = if (isLast) corner else 0.dp,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(if (selected) PanelHigh else PanelLow),
    ) {
        if (!isFirst) {
            Box(Modifier.padding(start = 12.dp).fillMaxWidth().height(1.dp).background(Border))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .graphicsLayer {
                    if (motionEnabled) {
                        alpha = entrance
                        translationY = (1f - entrance) * 12.dp.toPx()
                    }
                }
                .combinedClickable(onClick = onOpen, onLongClick = onOpenEditor)
                .padding(start = 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FolderCoverThumb(
                coverUri = style.imageUri,
                sims = sims,
                emoji = style.icon,
                accent = groupAccent(style.color),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontFamily = SansFamily,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (count == 1) "1 recipe" else "$count recipes",
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextMuted,
                )
            }
            Icon(IconChevronRight, contentDescription = null, tint = if (selected) Gold else TextDim, modifier = Modifier.size(16.dp))
        }
    }
}
