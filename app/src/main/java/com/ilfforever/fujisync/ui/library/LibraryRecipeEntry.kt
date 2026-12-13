package com.ilfforever.fujisync.ui.library

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.library.components.LibraryRecipeRow
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel

/** How library recipe cards are drawn, from the person's settings. */
internal data class LibraryCardOptions(
    val showImages: Boolean = false,
    val showCardImageCount: Boolean = true,
    val compactCards: Boolean = true,
)

/**
 * One recipe card wired to the library's state: selection, favourite, group picker and
 * open. Shared by the list on every screen size and the folder grid on wide tablets.
 */
@Composable
internal fun LibraryRecipeEntry(
    recipe: LibraryRecipeUiModel,
    state: LibraryScreenState,
    vm: LibraryViewModel,
    groupCounts: Map<String, Int>,
    cards: LibraryCardOptions,
    onOpenItem: (LibraryRecipeUiModel) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    fun haptic(effect: FujiHapticEffect) = FujiHaptics.perform(context, view, effect)

    LibraryRecipeRow(
        recipe = recipe,
        groups = state.visibleGroups,
        groupCounts = groupCounts,
        organizing = state.organizing,
        showImages = cards.showImages,
        showCardImageCount = cards.showCardImageCount,
        compactCards = cards.compactCards,
        customGroupRecipeId = state.customGroupRecipeId,
        customGroupDraft = state.customGroupDraft,
        onCustomGroupDraftChange = vm::setCustomGroupDraft,
        onStartCustomGroup = { vm.setCustomGroupRecipeId(recipe.id) },
        onCloseGroupPicker = { vm.setCustomGroupRecipeId(null) },
        onSaveCustomGroup = {
            vm.createGroupForRecipe(recipe.id, state.customGroupDraft)
            vm.setCustomGroupRecipeId(null)
        },
        onChangeGroup = { vm.changeRecipeGroup(recipe.id, it) },
        selected = recipe.id in state.selectedRecipeIds,
        selectionMode = state.selectedRecipeIds.isNotEmpty(),
        onToggleSelection = { vm.toggleSelection(recipe.id) },
        onStartSelection = {
            haptic(FujiHapticEffect.DragStart)
            vm.startSelection(recipe.id)
        },
        onOpenItem = { onOpenItem(recipe) },
        onToggleFavorite = {
            haptic(FujiHapticEffect.SoftSelection)
            vm.toggleFavorite(recipe.id)
        },
    )
}
