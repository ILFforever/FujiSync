package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.data.usb.FujiRecipeCamera
import com.ilfforever.fujisync.data.usb.WriteStatus
import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.toPreset
import com.ilfforever.fujisync.ui.model.toUiModel

/** What a recipe write left in the slot, and what to tell the user about it. */
internal data class SlotWriteReport(
    /** The slot as the camera holds it now. Null when it could not be read back after a refusal. */
    val inSlot: RecipeUiModel?,
    /** Null when the camera took everything that was sent. */
    val problem: String?,
)

/**
 * Writes [recipe] to [slot]. When the camera refuses any of it, the slot is read back, so the app
 * shows what is really there and not the recipe it meant to write.
 */
internal suspend fun FujiRecipeCamera.writeAndReport(slot: CameraSlot, recipe: RecipeUiModel): SlotWriteReport {
    val result = writePreset(recipe.toPreset(slot))
    if (result.isOk) return SlotWriteReport(inSlot = recipe.copy(slot = slot.label), problem = null)
    return SlotWriteReport(
        inSlot = runCatching { readPreset(slot).toUiModel() }.getOrNull(),
        problem = result.problemMessage(slot),
    )
}

/**
 * Names the settings the camera refused. Settings left out on purpose (a colour setting under a
 * monochrome simulation, or one this body does not have) are shown before the write instead.
 */
internal fun FujiRecipeCamera.WriteResult.problemMessage(slot: CameraSlot): String {
    if (blocked) return "This camera doesn't have this film simulation, so nothing was written to ${slot.label}."
    val refused = outcomes.filter { it.status == WriteStatus.Failed }.map { it.label }
    if (refused.isEmpty()) return "Nothing was written to ${slot.label}."
    return "Written to ${slot.label}, but the camera refused: ${refused.joinToString()}."
}
