package com.ilfforever.fujisync.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.adaptive.WideContentWidth
import com.ilfforever.fujisync.ui.library.components.GroupHeader
import com.ilfforever.fujisync.ui.library.components.LibraryDetailPlaceholder
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.theme.Bg

/**
 * Right pane of the library on wide tablets when nothing is open in it. With a folder open
 * it shows that folder's recipes as a two-column grid, while the list on the left keeps the
 * folders in view. Otherwise it is the empty "no recipe selected" note.
 */
@Composable
internal fun LibraryFolderPane(
    cards: LibraryCardOptions,
    onOpenItem: (LibraryRecipeUiModel) -> Unit,
) {
    // Same instance as LibraryScreen: both are scoped to the activity.
    val vm: LibraryViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val state by vm.screenState.collectAsState()
    val groupId = state.openGroup.takeIf { state.groupedView }
    if (groupId == null) {
        LibraryDetailPlaceholder()
        return
    }

    val groupById = state.visibleGroups.associateBy { it.id }
    val recipes = remember(state.sorted, groupId) { groupByFolder(state.sorted)[groupId].orEmpty() }
    val groupCounts = remember(state.data.recipes) { groupByFolder(state.data.recipes).mapValues { (_, r) -> r.size } }

    Box(
        modifier = Modifier.fillMaxSize().background(Bg).statusBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = WideContentWidth).fillMaxWidth()) {
            GroupHeader(
                label = folderFor(groupId, groupById).name,
                count = groupCounts[groupId] ?: 0,
                onBack = { vm.setOpenGroup(null) },
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 4.dp, end = 4.dp, bottom = 24.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(recipes.size, key = { idx -> recipes[idx].id }) { idx ->
                    LibraryRecipeEntry(
                        recipe = recipes[idx],
                        state = state,
                        vm = vm,
                        groupCounts = groupCounts,
                        cards = cards,
                        onOpenItem = onOpenItem,
                    )
                }
            }
        }
    }
}
