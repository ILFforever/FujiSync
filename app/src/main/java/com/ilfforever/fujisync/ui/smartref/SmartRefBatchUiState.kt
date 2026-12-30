package com.ilfforever.fujisync.ui.smartref

import android.net.Uri
import com.ilfforever.fujisync.ui.model.DuplicateMatch
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel

/** One picked photo and what its settings matched. */
data class SmartRefPhoto(
    val uri: Uri,
    /** The recipe this photo goes to, or null when nothing in the library is close enough. */
    val match: DuplicateMatch?,
    /** False when the file carries no Fujifilm recipe, such as an edited copy. */
    val readable: Boolean,
    /** Whether the photo is added on confirm. A tap on the review sheet flips it. */
    val included: Boolean = match != null,
)

/** The photos that matched one recipe, in the order they were picked. */
data class SmartRefRecipeGroup(val match: DuplicateMatch, val photos: List<SmartRefPhoto>) {
    val recipe: LibraryRecipeUiModel get() = match.libraryRecipe
}

/** What adding the batch did. The counts cover every photo that was included. */
data class SmartRefBatchReport(
    val added: Int,
    val recipes: Int,
    val alreadyThere: Int = 0,
    val failed: Int = 0,
    val noRoom: Int = 0,
    /** Recipes that hit their photo limit, by name. */
    val fullRecipes: List<String> = emptyList(),
)

/** Several photos on their way to their recipes: read, reviewed, added, reported. */
sealed interface SmartRefBatchUiState {
    data object Idle : SmartRefBatchUiState

    data class Reading(val current: Int, val total: Int) : SmartRefBatchUiState

    data class Review(val photos: List<SmartRefPhoto>, val adding: Boolean = false) : SmartRefBatchUiState {
        val groups: List<SmartRefRecipeGroup> = photos
            .filter { it.match != null }
            .groupBy { it.match!!.libraryRecipe.id }
            .values.map { SmartRefRecipeGroup(it.first().match!!, it) }
        val unmatched: List<SmartRefPhoto> = photos.filter { it.readable && it.match == null }
        val unreadable: List<SmartRefPhoto> = photos.filter { !it.readable }
        val includedCount: Int = photos.count { it.included }
    }

    data class Done(val report: SmartRefBatchReport) : SmartRefBatchUiState
}
