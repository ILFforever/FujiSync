package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.model.RecipeUiModel

/*
 * Saved sets (backups and composed sets) hold as many slots as the body they were made for:
 * four from an X-M5, seven from most others. Restoring one onto a different body writes only the
 * slots both have. A 7-slot set on an X-M5 writes C1 to C4 and skips C5 to C7; a 4-slot set on a
 * 7-slot body writes C1 to C4 and leaves the camera's C5 to C7 as they are.
 */

/** The part of this set that fits [cameraSlots], in slot order. */
internal fun List<RecipeUiModel>.fitToCamera(cameraSlots: List<CameraSlot>): List<RecipeUiModel> =
    cameraSlots.mapNotNull { slot -> firstOrNull { it.slot == slot.label }?.copy(slot = slot.label) }

/** Slots in this set that the body doesn't have, e.g. C5, C6 and C7 for a 7-slot set on an X-M5. */
internal fun List<RecipeUiModel>.slotsNotOn(cameraSlots: List<CameraSlot>): List<String> {
    val onCamera = cameraSlots.map { it.label }.toSet()
    return map { it.slot }.filter { it !in onCamera }
}

/** Camera slots this set leaves alone, e.g. C5, C6 and C7 for a 4-slot set on a 7-slot body. */
internal fun List<RecipeUiModel>.slotsLeftAlone(cameraSlots: List<CameraSlot>): List<String> {
    val inSet = map { it.slot }.toSet()
    return cameraSlots.map { it.label }.filter { it !in inSet }
}
