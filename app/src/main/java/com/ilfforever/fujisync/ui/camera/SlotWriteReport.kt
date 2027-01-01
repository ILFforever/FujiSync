package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.data.usb.FujiRecipeCamera
import com.ilfforever.fujisync.data.usb.PropertyWriteOutcome
import com.ilfforever.fujisync.data.usb.WriteStatus
import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.domain.model.FujiPropertyCode
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.toPreset
import com.ilfforever.fujisync.ui.model.toUiModel

/** What a recipe write left in the slot, and what to tell the user about it. */
internal data class SlotWriteReport(
    /** The slot as the camera holds it now. Null when it could not be read back after a refusal. */
    val inSlot: RecipeUiModel?,
    val result: SlotWriteStage,
)

/**
 * Writes [recipe] to [slot]. When the camera refuses any of it, the slot is read back, so the app
 * shows what is really there and not the recipe it meant to write.
 */
internal suspend fun FujiRecipeCamera.writeAndReport(slot: CameraSlot, recipe: RecipeUiModel): SlotWriteReport {
    val result = writePreset(recipe.toPreset(slot))
    if (result.isOk) return SlotWriteReport(inSlot = recipe.copy(slot = slot.label), result = SlotWriteStage.Written)
    val inSlot = runCatching { readPreset(slot).toUiModel() }.getOrNull()
    return SlotWriteReport(inSlot = inSlot, result = result.problem(slot, inSlot))
}

/**
 * Names the settings the camera refused. Settings left out on purpose (a colour setting under a
 * monochrome simulation, or one this body does not have) are shown before the write instead.
 */
private fun FujiRecipeCamera.WriteResult.problem(slot: CameraSlot, inSlot: RecipeUiModel?): SlotWriteStage {
    if (blocked) {
        return SlotWriteStage.Failed("This camera doesn't have this film simulation, so nothing was written to ${slot.label}.")
    }
    val refused = outcomes.filter { it.status == WriteStatus.Failed }
    if (refused.isEmpty()) return SlotWriteStage.Failed("Nothing was written to ${slot.label}.")
    return SlotWriteStage.Refused(
        settings = refused.map { RefusedSetting(it.label, inSlot?.valueOf(it)) },
        // A slot that can't be read back points to a lost connection, not to a setting's limits.
        advice = if (inSlot != null) isoAdvice(refused) else null,
    )
}

/** What the slot holds for a refused setting, in the words the recipe page uses. */
private fun RecipeUiModel.valueOf(outcome: PropertyWriteOutcome): String? = when (val property = outcome.property) {
    null -> name
    FujiPropertyCode.FilmSimulation -> sim
    FujiPropertyCode.WbShiftRed -> wb["WB Shift R"]
    FujiPropertyCode.WbShiftBlue -> wb["WB Shift B"]
    FujiPropertyCode.ColorTemperature -> wb["White Balance"]
    else -> effects[property.displayName] ?: tone[property.displayName] ?: wb[property.displayName]
}
