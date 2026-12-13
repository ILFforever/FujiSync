package com.ilfforever.fujisync.ui.library

import com.ilfforever.fujisync.ui.overlay.OverlayLayer
import com.ilfforever.fujisync.ui.overlay.BackHandler
import com.ilfforever.fujisync.ui.overlay.overlayStackOf
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.library.components.AddRecipeDrawer
import com.ilfforever.fujisync.ui.library.components.GroupHeader
import com.ilfforever.fujisync.ui.library.components.LibraryEmptySearchState
import com.ilfforever.fujisync.ui.library.components.LibraryCountRow
import com.ilfforever.fujisync.ui.library.components.LibraryHeader
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.theme.Bg

@Composable
fun LibraryScreen(
    showImages: Boolean = false,
    showCardImageCount: Boolean = true,
    compactCards: Boolean = true,
    favoritesOnTop: Boolean = false,
    scrollToTopSignal: Boolean = false,
    /**
     * Wide tablets: an open folder keeps the folder list here, highlighted, and its recipes
     * fill the right pane as a grid ([LibraryFolderPane]) instead of replacing this list.
     */
    wideFolders: Boolean = false,
    /** Called when a folder is opened, so a recipe open in the right pane can give way. */
    onFolderOpened: () -> Unit = {},
    onOpenItem: (LibraryRecipeUiModel) -> Unit,
    onCreateRecipe: () -> Unit,
    onAddGroupImage: (String) -> Unit,
    onImportFromPhoto: () -> Unit = {},
    onImportFromScreenshot: () -> Unit = {},
    onImportFromQr: () -> Unit = {},
    onScanTileGuide: () -> Unit = {},
    /** Opens Compose a set with the picked recipes, in list order. */
    onComposeSet: (List<LibraryRecipeUiModel>) -> Unit = {},
) {
    val vm: LibraryViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val state by vm.screenState.collectAsState()
    val context = LocalContext.current
    val view = LocalView.current
    fun haptic(effect: FujiHapticEffect) {
        FujiHaptics.perform(context, view, effect)
    }

    val enteredGroupIds = remember { mutableSetOf<String>() }
    var groupEntranceRun by remember { mutableStateOf(0) }
    DisposableEffect(Unit) { onDispose { enteredGroupIds.clear() } }
    var pullDistance by remember { mutableStateOf(0f) }
    var showAddDrawer by remember { mutableStateOf(false) }
    val lazyListState = androidx.compose.foundation.lazy.rememberLazyListState()
    // On wide tablets the list keeps showing folders while one is open on the right.
    val showFolderList = state.groupedView && (state.openGroup == null || wideFolders)

    LaunchedEffect(scrollToTopSignal) {
        if (scrollToTopSignal) {
            vm.resetToTop()
            lazyListState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(favoritesOnTop) { vm.setFavoritesOnTop(favoritesOnTop) }

    LaunchedEffect(state.groupedView, state.openGroup) {
        if (state.groupedView && state.openGroup == null) {
            enteredGroupIds.clear()
            groupEntranceRun += 1
        }
    }

    val nestedScrollConnection = remember(state.openGroup, showFolderList) {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(
                available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource,
            ): androidx.compose.ui.geometry.Offset {
                if (state.openGroup == null || showFolderList) return androidx.compose.ui.geometry.Offset.Zero
                if (available.y > 0 && lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset == 0) {
                    pullDistance += available.y
                    return available
                }
                if (available.y < 0 && pullDistance > 0) {
                    val consumed = available.y.coerceAtLeast(-pullDistance)
                    pullDistance += consumed
                    return androidx.compose.ui.geometry.Offset(0f, consumed)
                }
                return androidx.compose.ui.geometry.Offset.Zero
            }

            override suspend fun onPreFling(available: androidx.compose.ui.unit.Velocity): androidx.compose.ui.unit.Velocity {
                if (pullDistance > 450f) vm.setOpenGroup(null)
                pullDistance = 0f
                return androidx.compose.ui.unit.Velocity.Zero
            }
        }
    }

    val groupById = state.visibleGroups.associateBy { it.id }
    val visibleGrouped = remember(state.sorted, state.visibleGroups) { groupByFolder(state.sorted) }
    val allGrouped = remember(state.data.recipes, state.visibleGroups) { groupByFolder(state.data.recipes) }
    val groupCounts = remember(allGrouped) { allGrouped.mapValues { (_, r) -> r.size } }
    val searching = state.searchOpen || state.searchQuery.isNotBlank()
    val cards = LibraryCardOptions(showImages, showCardImageCount, compactCards)

    overlayStackOf(
        OverlayLayer(state.openGroup != null) { vm.setOpenGroup(null) },
        OverlayLayer(state.editingGroup != null) { vm.setEditingGroup(null) },
        OverlayLayer(state.selectedRecipeIds.isNotEmpty()) { vm.clearSelection() },
        OverlayLayer(showAddDrawer) { showAddDrawer = false },
    ).BackHandler()

    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            LibraryHeader(
                searching = searching,
                searchQuery = state.searchQuery,
                onSearchQueryChange = vm::setSearchQuery,
                onOpenSearch = { vm.setSearchOpen(true) },
                onCloseSearch = {
                    if (state.searchQuery.isBlank()) vm.setSearchOpen(false) else vm.setSearchQuery("")
                },
                onOpenFilter = {
                    haptic(FujiHapticEffect.SheetOpen)
                    vm.setFilterOpen(true)
                },
                onOpenAdd = { showAddDrawer = true },
            )

            // Count + sort row; doubles as the selection header after a long press
            LibraryCountRow(
                countLabel = if (state.activeFilterCount > 0 || state.searchQuery.isNotBlank()) {
                    "${state.sorted.size} OF ${state.data.recipes.size} RECIPES"
                } else {
                    "${state.sorted.size} RECIPES"
                },
                selectedCount = state.selectedRecipeIds.size,
                groupedView = state.groupedView,
                organizing = state.organizing,
                openGroup = if (showFolderList) null else state.openGroup,
                onToggleGroupedView = {
                    haptic(FujiHapticEffect.Confirm)
                    vm.setGroupedView(!state.groupedView)
                },
                onModeClick = {
                    if (showFolderList) vm.setCreateGroupOpen(true) else vm.setOrganizing(!state.organizing)
                },
                onSelectAll = {
                    haptic(FujiHapticEffect.SoftSelection)
                    val visible = state.openGroup?.let { visibleGrouped[it].orEmpty() } ?: state.sorted
                    vm.setSelectedRecipeIds(visible.map { it.id }.toSet())
                },
                onClearSelection = {
                    haptic(FujiHapticEffect.SheetDismiss)
                    vm.clearSelection()
                },
            )

            // Recipe list
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize().nestedScroll(nestedScrollConnection),
            ) {
                if (state.sorted.isEmpty()) {
                    item(key = "library-empty-search") {
                        LibraryEmptySearchState(
                            searching = state.searchQuery.isNotBlank(),
                            loadError = state.data.loadError,
                        )
                    }
                }
                if (showFolderList) {
                    libraryFolderRows(
                        entries = folderEntries(state.visibleGroups, visibleGrouped, groupCounts),
                        groupStyles = state.data.groupStyles,
                        entranceRun = groupEntranceRun,
                        enteredIds = enteredGroupIds,
                        selectedId = if (wideFolders) state.openGroup else null,
                        onOpen = { groupId ->
                            haptic(FujiHapticEffect.SoftSelection)
                            vm.setOpenGroup(groupId)
                            onFolderOpened()
                        },
                        onOpenEditor = { groupId ->
                            if (state.editingGroup == null) {
                                haptic(FujiHapticEffect.SheetOpen)
                                vm.setEditingGroup(groupId)
                            }
                        },
                    )
                } else {
                    val groupId = state.openGroup.takeIf { state.groupedView }
                    val recipes = if (groupId != null) visibleGrouped[groupId].orEmpty() else state.sorted
                    if (groupId != null) {
                        item(key = "open-group-$groupId") {
                            GroupHeader(
                                label = folderFor(groupId, groupById).name,
                                count = groupCounts[groupId] ?: 0,
                                onBack = { vm.setOpenGroup(null) },
                            )
                        }
                    }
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
                item { Spacer(Modifier.height(if (state.selectedRecipeIds.isEmpty()) 24.dp else 92.dp)) }
            }
        }

        LibraryOverlays(
            state = state,
            vm = vm,
            groupById = groupById,
            groupCounts = groupCounts,
            onAddGroupImage = onAddGroupImage,
            onComposeSet = onComposeSet,
        )

        if (showAddDrawer) {
            fun pick(action: () -> Unit) {
                haptic(FujiHapticEffect.Selection)
                showAddDrawer = false
                action()
            }
            AddRecipeDrawer(
                onCreateRecipe = { pick(onCreateRecipe) },
                onImportFromPhoto = { pick(onImportFromPhoto) },
                onImportFromScreenshot = { pick(onImportFromScreenshot) },
                onImportFromQr = { pick(onImportFromQr) },
                onScanTileGuide = { pick(onScanTileGuide) },
                onDismiss = { showAddDrawer = false },
            )
        }
    }
}
