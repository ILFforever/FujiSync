package com.ilfforever.fujisync.ui.model

enum class DuplicateMatchKind { ExactSettings, SameName, Similar }

data class DuplicateMatch(
    val libraryRecipe: LibraryRecipeUiModel,
    val kind: DuplicateMatchKind,
)

data class DuplicateDialogState(
    val incomingRecipe: RecipeUiModel,
    val source: LibraryRecipeSource?,
    val topMatch: DuplicateMatch,
)

data class SmartRefResult(
    val matchedRecipe: LibraryRecipeUiModel,
    val matchKind: DuplicateMatchKind,
    val localImageUri: String,
    val isAlreadyRef: Boolean = false,
    /** The settings read from the photo, compared with [matchedRecipe] on the result sheet. */
    val photoRecipe: RecipeUiModel? = null,
    /** The photo limit, set only when [matchedRecipe] has already reached it. */
    val fullAtLimit: Int? = null,
) {
    val canAdd: Boolean get() = !isAlreadyRef && fullAtLimit == null
}


data class SaveAllSkipped(
    val slot: String,
    val name: String,
    val sim: String,
    val matchKind: DuplicateMatchKind,
    val matchedName: String,
)

data class SaveAllReport(
    val saved: Int,
    val skipped: List<SaveAllSkipped>,
) {
    val hasSkipped: Boolean get() = skipped.isNotEmpty()
}
