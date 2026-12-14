package com.ilfforever.fujisync.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.ilfforever.fujisync.ui.components.DeleteConfirmDialog
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.library.components.BulkGroupDialog
import com.ilfforever.fujisync.ui.library.components.CreateLibraryGroupDialog
import com.ilfforever.fujisync.ui.library.components.LibraryFilterSheet
import com.ilfforever.fujisync.ui.library.components.LibraryGroupEditorSheet
import com.ilfforever.fujisync.ui.library.components.LibrarySelectionBar
import com.ilfforever.fujisync.ui.model.LibraryGroupStyle
import com.ilfforever.fujisync.ui.model.LibraryGroupUiModel
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel

/**
 * Everything the library draws over its list: the folder settings sheet, the new folder
 * and add-to-folder dialogs, the selection bar, the filter sheet and the delete check.
 */
@Composable
internal fun BoxScope.LibraryOverlays(
    state: LibraryScreenState,
    vm: LibraryViewModel,
    groupById: Map<String, LibraryGroupUiModel>,
    groupCounts: Map<String, Int>,
    onAddGroupImage: (String) -> Unit,
    onComposeSet: (List<LibraryRecipeUiModel>) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    fun haptic(effect: FujiHapticEffect) = FujiHaptics.perform(context, view, effect)

    state.editingGroup?.let { groupId ->
        val group = folderFor(groupId, groupById)
        val isSystemGroup = groupId == LibraryUngroupedFilterId
        LibraryGroupEditorSheet(
            group = group.name,
            count = groupCounts[groupId] ?: 0,
            style = state.data.groupStyles[groupId] ?: LibraryGroupStyle(),
            canRename = !isSystemGroup,
            canDelete = !isSystemGroup,
            onChangeStyle = { vm.changeGroupStyle(groupId, it) },
            onRename = { nextName ->
                val renamed = nextName.trim()
                if (renamed.isNotBlank() && renamed != group.name) vm.renameGroup(groupId, renamed)
            },
            onAddImage = { onAddGroupImage(groupId) },
            onDelete = {
                vm.setEditingGroup(null)
                vm.deleteGroup(groupId)
            },
            onDismiss = { vm.setEditingGroup(null) },
        )
    }

    if (state.createGroupOpen) {
        CreateLibraryGroupDialog(
            onDismiss = { vm.setCreateGroupOpen(false) },
            onCreate = { name ->
                vm.createGroup(name)
                vm.setCreateGroupOpen(false)
            },
        )
    }

    AnimatedVisibility(
        visible = state.selectedRecipeIds.isNotEmpty(),
        enter = fadeIn(tween(120)) + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut(tween(120)) + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = Modifier.align(Alignment.BottomCenter),
    ) {
        LibrarySelectionBar(
            onComposeSet = {
                haptic(FujiHapticEffect.SheetOpen)
                val picked = state.data.recipes.filter { it.id in state.selectedRecipeIds }
                vm.clearSelection()
                onComposeSet(picked)
            },
            onAddToGroup = {
                haptic(FujiHapticEffect.SheetOpen)
                vm.setBulkGroupOpen(true)
            },
            onDelete = {
                haptic(FujiHapticEffect.Reject)
                vm.setPendingBatchDelete(true)
            },
        )
    }

    if (state.bulkGroupOpen) {
        BulkGroupDialog(
            selectedCount = state.selectedRecipeIds.size,
            groups = state.visibleGroups,
            onDismiss = { vm.setBulkGroupOpen(false) },
            onSelectGroup = { groupId ->
                haptic(FujiHapticEffect.Confirm)
                vm.changeRecipesGroup(state.selectedRecipeIds, groupId)
                vm.setBulkGroupOpen(false)
            },
            onCreateGroup = { name ->
                haptic(FujiHapticEffect.Confirm)
                vm.createGroupForRecipes(state.selectedRecipeIds, name)
                vm.setBulkGroupOpen(false)
            },
        )
    }

    if (state.filterOpen) {
        LibraryFilterSheet(
            sortBy = state.data.sort,
            onChangeSort = { vm.setSort(it) },
            filterFavorites = state.filterFavorites,
            onToggleFilterFavorites = { vm.setFilterFavorites(!state.filterFavorites) },
            photoFilter = state.filterPhotoState,
            onChangePhotoFilter = { vm.setFilterPhotoState(it) },
            groups = state.visibleGroups,
            groupCounts = groupCounts,
            selectedGroupId = state.filterGroupId,
            onSelectGroup = { vm.setFilterGroupId(it) },
            sourceOptions = state.sourceOptions,
            selectedSourceKey = state.filterSourceKey,
            onSelectSource = { vm.setFilterSourceKey(it) },
            filmSimOptions = state.filmSimOptions,
            selectedFilmSim = state.filterFilmSim,
            onSelectFilmSim = { vm.setFilterFilmSim(it) },
            activeFilterCount = state.activeFilterCount,
            resultCount = state.sorted.size,
            onClearFilters = {
                haptic(FujiHapticEffect.SheetDismiss)
                vm.clearFilters()
            },
            onDismiss = { vm.setFilterOpen(false) },
        )
    }

    if (state.pendingBatchDelete) {
        val count = state.selectedRecipeIds.size
        DeleteConfirmDialog(
            title = if (count == 1) "1 Recipe" else "$count Recipes",
            body = "These recipes will be permanently removed from your library.",
            confirmLabel = "Delete",
            onConfirm = {
                vm.deleteRecipes(state.selectedRecipeIds)
                vm.setPendingBatchDelete(false)
            },
            onDismiss = { vm.setPendingBatchDelete(false) },
        )
    }
}
