package com.ilfforever.fujisync.ui.library.components

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.adaptive.SheetPlacement
import com.ilfforever.fujisync.ui.adaptive.alignment
import com.ilfforever.fujisync.ui.adaptive.enter
import com.ilfforever.fujisync.ui.adaptive.exit
import com.ilfforever.fujisync.ui.adaptive.shape
import com.ilfforever.fujisync.ui.adaptive.sheetFrame
import com.ilfforever.fujisync.ui.adaptive.sheetPlacement
import com.ilfforever.fujisync.ui.components.GoldButton
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.library.LibraryPhotoFilter
import com.ilfforever.fujisync.ui.library.LibraryUngroupedFilterId
import com.ilfforever.fujisync.ui.model.LibraryGroupUiModel
import com.ilfforever.fujisync.ui.theme.PanelLow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The library's filter and sort sheet. Sort is a plain list; each filter is one row that says
 * what it's set to and opens a picker on a second page. The gold button closes the sheet and
 * says how many recipes the current choices leave.
 */
@Composable
internal fun LibraryFilterSheet(
    sortBy: String,
    onChangeSort: (String) -> Unit,
    filterFavorites: Boolean,
    onToggleFilterFavorites: () -> Unit,
    photoFilter: LibraryPhotoFilter,
    onChangePhotoFilter: (LibraryPhotoFilter) -> Unit,
    groups: List<LibraryGroupUiModel>,
    groupCounts: Map<String, Int>,
    selectedGroupId: String?,
    onSelectGroup: (String?) -> Unit,
    sourceOptions: List<Pair<String, String>>,
    selectedSourceKey: String?,
    onSelectSource: (String?) -> Unit,
    filmSimOptions: List<String>,
    selectedFilmSim: String?,
    onSelectFilmSim: (String?) -> Unit,
    activeFilterCount: Int,
    resultCount: Int,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit,
) {
    val motionEnabled = ValueAnimator.areAnimatorsEnabled()
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(!motionEnabled) }
    var picker by remember { mutableStateOf<FilterPicker?>(null) }
    val context = LocalContext.current
    val view = LocalView.current
    val maxSheetHeight = (LocalConfiguration.current.screenHeightDp * 0.88f).dp
    // Tablets get a right-hand side sheet, so the library stays in view while you filter.
    val placement = sheetPlacement(tablet = SheetPlacement.Side)

    fun dismissWithMotion() {
        FujiHaptics.perform(context, view, FujiHapticEffect.DrawerSwooshDismiss)
        if (!motionEnabled) { onDismiss(); return }
        scope.launch { visible = false; delay(180); onDismiss() }
    }

    BackHandler { if (picker != null) picker = null else dismissWithMotion() }
    LaunchedEffect(motionEnabled) {
        visible = true
        FujiHaptics.perform(context, view, FujiHapticEffect.DrawerSwooshOpen)
    }

    val overlayAlpha by updateTransition(targetState = visible, label = "filter-overlay").animateFloat(
        transitionSpec = { tween(if (targetState) 170 else 120, easing = FastOutSlowInEasing) },
        label = "filter-overlay-alpha",
    ) { if (it) 1f else 0f }

    val photoOptions = listOf(
        FilterOption(LibraryPhotoFilter.All.name, "Any"),
        FilterOption(LibraryPhotoFilter.WithPhotos.name, "With photos"),
        FilterOption(LibraryPhotoFilter.NoPhotos.name, "Without photos"),
    )
    val groupOptions = listOf(FilterOption(null, "Any"), FilterOption(LibraryUngroupedFilterId, "Ungrouped")) +
        groups.map { FilterOption(it.id, it.name, detail = (groupCounts[it.id] ?: 0).toString()) }
    val sourceOptionList = listOf(FilterOption(null, "Any")) + sourceOptions.map { (key, label) -> FilterOption(key, label) }
    val filmSimOptionList = listOf(FilterOption(null, "Any")) + filmSimOptions.map { FilterOption(it, it) }

    fun pick(action: () -> Unit) {
        FujiHaptics.perform(context, view, FujiHapticEffect.Selection)
        action()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LibrarySheetOverlay.copy(alpha = 0.88f * overlayAlpha))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = ::dismissWithMotion),
        contentAlignment = placement.alignment,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = placement.enter(),
            exit = placement.exit(),
        ) {
            Column(
                modifier = Modifier
                    .sheetFrame(placement)
                    .then(
                        // A side sheet runs the full height, so it clears the status bar instead.
                        if (placement == SheetPlacement.Side) Modifier.statusBarsPadding()
                        else Modifier.heightIn(max = maxSheetHeight)
                    )
                    .clip(placement.shape(22.dp))
                    .background(PanelLow)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp),
            ) {
                AnimatedContent(
                    targetState = picker,
                    transitionSpec = {
                        val forward = targetState != null
                        (slideInHorizontally(tween(220)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(tween(180)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(120)))
                    },
                    modifier = Modifier.weight(1f, fill = false),
                    label = "filter-page",
                ) { page ->
                    when (page) {
                        null -> FilterSheetMain(
                            sortBy = sortBy,
                            onChangeSort = { pick { onChangeSort(it) } },
                            filterFavorites = filterFavorites,
                            onToggleFilterFavorites = { pick(onToggleFilterFavorites) },
                            filmSimValue = selectedFilmSim,
                            photosValue = photoOptions.firstOrNull { it.value == photoFilter.name && photoFilter != LibraryPhotoFilter.All }?.label,
                            groupValue = groupOptions.firstOrNull { it.value != null && it.value == selectedGroupId }?.label,
                            sourceValue = sourceOptionList.firstOrNull { it.value != null && it.value == selectedSourceKey }?.label,
                            showGroup = groups.isNotEmpty() || selectedGroupId != null,
                            showSource = sourceOptions.isNotEmpty(),
                            activeFilterCount = activeFilterCount,
                            onClearFilters = onClearFilters,
                            onOpenPicker = { picker = it },
                        )
                        FilterPicker.FilmSim -> FilterPickerPage(
                            title = page.title,
                            options = filmSimOptionList,
                            selectedValue = selectedFilmSim,
                            onPick = { value -> pick { onSelectFilmSim(value) }; picker = null },
                            onBack = { picker = null },
                        )
                        FilterPicker.Photos -> FilterPickerPage(
                            title = page.title,
                            options = photoOptions,
                            selectedValue = photoFilter.name,
                            onPick = { value ->
                                pick { onChangePhotoFilter(LibraryPhotoFilter.entries.firstOrNull { it.name == value } ?: LibraryPhotoFilter.All) }
                                picker = null
                            },
                            onBack = { picker = null },
                        )
                        FilterPicker.Group -> FilterPickerPage(
                            title = page.title,
                            options = groupOptions,
                            selectedValue = selectedGroupId,
                            onPick = { value -> pick { onSelectGroup(value) }; picker = null },
                            onBack = { picker = null },
                        )
                        FilterPicker.Source -> FilterPickerPage(
                            title = page.title,
                            options = sourceOptionList,
                            selectedValue = selectedSourceKey,
                            onPick = { value -> pick { onSelectSource(value) }; picker = null },
                            onBack = { picker = null },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                GoldButton(
                    label = when (resultCount) {
                        0 -> "No recipes match"
                        1 -> "Show 1 recipe"
                        else -> "Show $resultCount recipes"
                    },
                    onClick = ::dismissWithMotion,
                    enabled = resultCount > 0,
                    height = 52.dp,
                )
            }
        }
    }
}
