package com.ilfforever.fujisync.ui.library

import com.ilfforever.fujisync.ui.library.components.LibraryFolderGridItem
import com.ilfforever.fujisync.ui.library.components.isGeneratedGroupId
import com.ilfforever.fujisync.ui.model.LibraryGroupUiModel
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel

/** Recipes keyed by folder id. A recipe in two folders appears in both; one in none goes to Ungrouped. */
internal fun groupByFolder(recipes: List<LibraryRecipeUiModel>): Map<String, List<LibraryRecipeUiModel>> =
    recipes
        .flatMap { recipe ->
            if (recipe.groupIds.isEmpty()) listOf(LibraryUngroupedFilterId to recipe)
            else recipe.groupIds.map { groupId -> groupId to recipe }
        }
        .groupBy({ it.first }, { it.second })

/** The folder behind [groupId], with a name for Ungrouped and for a folder that was removed. */
internal fun folderFor(groupId: String, groupById: Map<String, LibraryGroupUiModel>): LibraryGroupUiModel =
    if (groupId == LibraryUngroupedFilterId) {
        LibraryGroupUiModel(groupId, "Ungrouped")
    } else {
        groupById[groupId] ?: LibraryGroupUiModel(groupId, "Library")
    }

/**
 * The folder list in order: Ungrouped first when it has recipes, then every folder that
 * has a match for the current search and filters, or that the app made itself.
 */
internal fun folderEntries(
    visibleGroups: List<LibraryGroupUiModel>,
    visibleGrouped: Map<String, List<LibraryRecipeUiModel>>,
    groupCounts: Map<String, Int>,
): List<LibraryFolderGridItem> {
    val entries = visibleGroups.mapNotNull { group ->
        val groupRecipes = visibleGrouped[group.id].orEmpty()
        if (groupRecipes.isNotEmpty() || group.id.isGeneratedGroupId()) {
            LibraryFolderGridItem(group = group, recipes = groupRecipes, count = groupCounts[group.id] ?: 0)
        } else {
            null
        }
    }
    val ungroupedRecipes = visibleGrouped[LibraryUngroupedFilterId].orEmpty()
    if (ungroupedRecipes.isEmpty()) return entries
    return listOf(
        LibraryFolderGridItem(
            group = folderFor(LibraryUngroupedFilterId, emptyMap()),
            recipes = ungroupedRecipes,
            count = groupCounts[LibraryUngroupedFilterId] ?: 0,
        ),
    ) + entries
}
