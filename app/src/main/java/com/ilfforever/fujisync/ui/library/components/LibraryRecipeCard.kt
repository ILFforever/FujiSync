package com.ilfforever.fujisync.ui.library.components

import android.animation.ValueAnimator
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ilfforever.fujisync.ui.components.FilmSimBadgeImage
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.components.IconStar
import com.ilfforever.fujisync.ui.components.IconStarFilled
import com.ilfforever.fujisync.ui.model.LibraryGroupUiModel
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * One recipe in the Library list, drawn as a lifted card: optional photo, the film
 * simulation and save date above the name, then the eight key settings as a grid.
 * Long press starts selection; while selecting, a tap toggles the card.
 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
internal fun LibraryRecipeRow(
    recipe: LibraryRecipeUiModel,
    groups: List<LibraryGroupUiModel>,
    groupCounts: Map<String, Int>,
    organizing: Boolean,
    showImages: Boolean = false,
    showCardImageCount: Boolean = true,
    compactCards: Boolean = true,
    customGroupRecipeId: String?,
    customGroupDraft: String,
    onCustomGroupDraftChange: (String) -> Unit,
    onStartCustomGroup: () -> Unit,
    onCloseGroupPicker: () -> Unit,
    onSaveCustomGroup: () -> Unit,
    onChangeGroup: (String) -> Unit,
    selected: Boolean,
    selectionMode: Boolean,
    onToggleSelection: () -> Unit,
    onStartSelection: () -> Unit,
    onOpenItem: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val showPhoto = showImages && recipe.referenceImageUris.isNotEmpty() && !organizing
    val cells = librarySettingCells(recipe)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(shape)
            .background(PanelLow)
            .then(if (selected) Modifier.border(1.5.dp, Gold, shape) else Modifier)
            .combinedClickable(
                enabled = !organizing,
                onClick = { if (selectionMode) onToggleSelection() else onOpenItem() },
                onLongClick = onStartSelection,
            )
            .padding(bottom = 6.dp),
    ) {
        if (showPhoto) {
            RecipeCardPhoto(
                recipe = recipe,
                showCardImageCount = showCardImageCount,
                selectionMode = selectionMode,
                selected = selected,
                onToggleFavorite = onToggleFavorite,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = if (showPhoto) 16.dp else 8.dp, top = 12.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilmSimBadgeImage(sim = recipe.sim, size = 20.dp)
                Text(
                    text = recipe.sim.uppercase(),
                    fontFamily = SansFamily,
                    fontSize = 12.sp,
                    letterSpacing = 2.4.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Saved ${recipe.saved}",
                    fontFamily = SansFamily,
                    fontSize = 12.sp,
                    color = TextDim,
                    maxLines = 1,
                )
                if (!showPhoto) {
                    FavoriteOrSelect(
                        favorite = recipe.favorite,
                        selectionMode = selectionMode,
                        selected = selected,
                        idleTint = TextDim,
                        onToggleFavorite = onToggleFavorite,
                    )
                }
            }
            Text(
                text = recipe.name,
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = (-0.3).sp,
                color = TextPrimary,
                modifier = Modifier.padding(top = 4.dp),
            )
            if ((showPhoto || !compactCards) && recipe.description.isNotBlank()) {
                Text(
                    text = recipe.description,
                    fontFamily = SansFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            if (organizing) {
                Spacer(Modifier.height(12.dp))
                GroupAssignmentRow(
                    recipe = recipe,
                    groups = groups,
                    groupCounts = groupCounts,
                    customGroupRecipeId = customGroupRecipeId,
                    customGroupDraft = customGroupDraft,
                    onCustomGroupDraftChange = onCustomGroupDraftChange,
                    onStartCustomGroup = onStartCustomGroup,
                    onCloseGroupPicker = onCloseGroupPicker,
                    onSaveCustomGroup = onSaveCustomGroup,
                    onChangeGroup = onChangeGroup,
                )
            } else if (compactCards && cells.isNotEmpty()) {
                LibraryRecipeSummaryLine(cells = cells, modifier = Modifier.padding(top = 8.dp, end = 8.dp))
            } else if (cells.isEmpty() && recipe.pills.isNotEmpty()) {
                // Older recipes only carry the short summary, so show it as one quiet line.
                Text(
                    text = recipe.pills.joinToString("  ·  "),
                    fontFamily = SansFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        if (!compactCards && !organizing && cells.isNotEmpty()) {
            LibraryRecipeSettingsGrid(cells = cells, modifier = Modifier.padding(horizontal = 6.dp))
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun RecipeCardPhoto(
    recipe: LibraryRecipeUiModel,
    showCardImageCount: Boolean,
    selectionMode: Boolean,
    selected: Boolean,
    onToggleFavorite: () -> Unit,
) {
    val context = LocalContext.current
    val count = recipe.referenceImageUris.size
    val pagerState = rememberPagerState { count }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .clipToBounds(),
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = count > 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.parse(recipe.referenceImageUris[page]))
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .background(PanelGroupBg),
            )
        }
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)) {
            FavoriteOrSelect(
                favorite = recipe.favorite,
                selectionMode = selectionMode,
                selected = selected,
                idleTint = TextPrimary.copy(alpha = 0.8f),
                markSize = 26.dp,
                onToggleFavorite = onToggleFavorite,
            )
        }
        if (count > 1 && showCardImageCount) {
            Text(
                text = "${pagerState.currentPage + 1} / $count",
                fontFamily = SansFamily,
                fontSize = 11.sp,
                color = TextPrimary.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Bg.copy(alpha = 0.6f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            )
        }
    }
}

/** The star when browsing, or the selection check while picking recipes. */
@Composable
private fun FavoriteOrSelect(
    favorite: Boolean,
    selectionMode: Boolean,
    selected: Boolean,
    idleTint: Color,
    markSize: Dp = 22.dp,
    onToggleFavorite: () -> Unit,
) {
    if (selectionMode) {
        Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
            SelectionMark(selected = selected, size = markSize)
        }
    } else {
        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
            Icon(
                if (favorite) IconStarFilled else IconStar,
                contentDescription = if (favorite) "Remove favorite" else "Add favorite",
                tint = if (favorite) Gold else idleTint,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
internal fun SelectionMark(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected && ValueAnimator.areAnimatorsEnabled()) 1.03f else 1f,
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "library-selection-mark-scale",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(size)
            .clip(CircleShape)
            .background(if (selected) Gold else Bg.copy(alpha = 0.45f))
            .border(1.dp, if (selected) Gold else TextMuted.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                IconCheck,
                contentDescription = null,
                tint = Bg,
                modifier = Modifier.size(size * 0.6f),
            )
        }
    }
}
