package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.ui.model.RecipeUiModel

/** One recipe on its way to a slot, from the press of the button until the user has seen the result. */
data class SlotWriteState(
    val slot: String,
    /** The recipe as the page that started the write shows it. */
    val recipe: RecipeUiModel,
    val stage: SlotWriteStage = SlotWriteStage.Writing,
) {
    /** True when [page] is the recipe this write came from, so the page shows the result itself. */
    fun isFrom(page: RecipeUiModel?): Boolean =
        page != null && page.libraryId == recipe.libraryId && page.slot == recipe.slot && page.name == recipe.name
}

sealed interface SlotWriteStage {
    data object Writing : SlotWriteStage
    data object Written : SlotWriteStage

    /** The recipe is in the slot, apart from [settings]. [advice] says how to fix it, when known. */
    data class Refused(val settings: List<RefusedSetting>, val advice: String? = null) : SlotWriteStage

    /** The write didn't start or didn't finish. */
    data class Failed(val reason: String) : SlotWriteStage
}

/** A setting the camera wouldn't take, and what the slot still has. [kept] is null when unknown. */
data class RefusedSetting(val label: String, val kept: String?)
