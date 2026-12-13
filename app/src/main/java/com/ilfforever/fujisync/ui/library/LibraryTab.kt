package com.ilfforever.fujisync.ui.library

import androidx.compose.runtime.Composable
import com.ilfforever.fujisync.ui.adaptive.ListDetailRow
import com.ilfforever.fujisync.ui.model.AppSettings
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel

/**
 * The Library tab. Phones and narrow tablets get the list alone. Wide tablets get the list
 * on the left and, on the right, either the open recipe (drawn by the app's overlays) or
 * the open folder's recipes as a grid.
 */
@Composable
fun LibraryTab(
    settings: AppSettings,
    scrollToTopSignal: Boolean,
    twoPane: Boolean,
    /** A recipe fills the right pane; the folder grid stays hidden under it. */
    detailOpen: Boolean,
    onOpenItem: (LibraryRecipeUiModel) -> Unit,
    onCloseDetail: () -> Unit,
    onCreateRecipe: () -> Unit,
    onAddGroupImage: (String) -> Unit,
    onImportFromPhoto: () -> Unit,
    onImportFromScreenshot: () -> Unit,
    onImportFromQr: () -> Unit,
    onScanTileGuide: () -> Unit,
    onComposeSet: (List<LibraryRecipeUiModel>) -> Unit,
) {
    val cards = LibraryCardOptions(
        showImages = settings.showLibraryImages,
        showCardImageCount = settings.showCardImageCount,
        compactCards = settings.compactLibraryCards,
    )
    val list: @Composable () -> Unit = {
        LibraryScreen(
            showImages = cards.showImages,
            showCardImageCount = cards.showCardImageCount,
            compactCards = cards.compactCards,
            favoritesOnTop = settings.favoritesOnTop,
            scrollToTopSignal = scrollToTopSignal,
            wideFolders = twoPane,
            onFolderOpened = { if (twoPane) onCloseDetail() },
            onOpenItem = onOpenItem,
            onCreateRecipe = onCreateRecipe,
            onAddGroupImage = onAddGroupImage,
            onImportFromPhoto = onImportFromPhoto,
            onImportFromScreenshot = onImportFromScreenshot,
            onImportFromQr = onImportFromQr,
            onScanTileGuide = onScanTileGuide,
            onComposeSet = onComposeSet,
        )
    }
    if (twoPane) {
        ListDetailRow(
            list = list,
            detail = { if (!detailOpen) LibraryFolderPane(cards = cards, onOpenItem = onOpenItem) },
        )
    } else {
        list()
    }
}
