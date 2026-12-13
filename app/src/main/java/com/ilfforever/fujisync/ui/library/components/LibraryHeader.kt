package com.ilfforever.fujisync.ui.library.components

import android.animation.ValueAnimator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconClose
import com.ilfforever.fujisync.ui.components.IconFilter
import com.ilfforever.fujisync.ui.components.IconPlus
import com.ilfforever.fujisync.ui.components.IconSearch
import com.ilfforever.fujisync.ui.components.Wordmark
import com.ilfforever.fujisync.ui.library.components.LibrarySearchField
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Library page top: the wordmark, then the LIBRARY title that swaps for a search field,
 * with search, filter and add buttons on the right.
 */
@Composable
internal fun LibraryHeader(
    searching: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onOpenSearch: () -> Unit,
    /** Clears the query first; closes search once it is empty. */
    onCloseSearch: () -> Unit,
    onOpenFilter: () -> Unit,
    onOpenAdd: () -> Unit,
) {
    val headerMotionEnabled = ValueAnimator.areAnimatorsEnabled()
    val headerEnterSpec = tween<Float>(durationMillis = if (headerMotionEnabled) 260 else 0, easing = FastOutSlowInEasing)
    val headerExitSpec = tween<Float>(durationMillis = if (headerMotionEnabled) 190 else 0, easing = FastOutSlowInEasing)
    val headerOffsetEnterSpec = if (headerMotionEnabled) {
        spring<IntOffset>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow, visibilityThreshold = IntOffset.VisibilityThreshold)
    } else tween(0)
    val headerOffsetExitSpec = if (headerMotionEnabled) {
        spring<IntOffset>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium, visibilityThreshold = IntOffset.VisibilityThreshold)
    } else tween(0)
    val headerSizeSpec = if (headerMotionEnabled) {
        spring<IntSize>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow, visibilityThreshold = IntSize.VisibilityThreshold)
    } else tween(0)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Bg)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.height(28.dp), contentAlignment = Alignment.CenterStart) {
                Wordmark()
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = headerSizeSpec)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .animateContentSize(animationSpec = headerSizeSpec),
                contentAlignment = Alignment.CenterStart,
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = !searching,
                    enter = fadeIn(headerEnterSpec) + slideInHorizontally(animationSpec = headerOffsetEnterSpec, initialOffsetX = { -it / 8 }),
                    exit = fadeOut(headerExitSpec) + slideOutHorizontally(animationSpec = headerOffsetExitSpec, targetOffsetX = { -it / 8 }),
                ) {
                    Text("LIBRARY", fontFamily = SansFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, letterSpacing = 0.4.sp, color = TextPrimary)
                }
                androidx.compose.animation.AnimatedVisibility(
                    visible = searching,
                    enter = fadeIn(headerEnterSpec) + slideInHorizontally(animationSpec = headerOffsetEnterSpec, initialOffsetX = { it / 10 }),
                    exit = fadeOut(headerExitSpec) + slideOutHorizontally(animationSpec = headerOffsetExitSpec, targetOffsetX = { it / 10 }),
                ) {
                    LibrarySearchField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.height(36.dp),
            ) {
                // Search / Close — always in the same slot, crossfade in-place
                Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !searching,
                        enter = fadeIn(headerEnterSpec),
                        exit = fadeOut(headerExitSpec),
                    ) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(IconSearch, contentDescription = "Search", tint = TextPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = searching,
                        enter = fadeIn(headerEnterSpec),
                        exit = fadeOut(headerExitSpec),
                    ) {
                        IconButton(
                            onClick = onCloseSearch,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(IconClose, contentDescription = "Close search", tint = TextPrimary, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                // Filter — never moves
                IconButton(
                    onClick = onOpenFilter,
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(IconFilter, contentDescription = "Filter and sort", tint = TextPrimary, modifier = Modifier.size(20.dp))
                }
                // + — fades out when search is active
                androidx.compose.animation.AnimatedVisibility(
                    visible = !searching,
                    enter = fadeIn(headerEnterSpec),
                    exit = fadeOut(headerExitSpec),
                ) {
                    Box(
                        modifier = Modifier.size(28.dp).clip(CircleShape).background(Gold).clickable(onClick = onOpenAdd),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(IconPlus, contentDescription = "Add", tint = Bg, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
