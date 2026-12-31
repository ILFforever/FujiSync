package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.model.RecipeUiModel

/*
 * Saved sets (backups and composed sets) hold as many slots as the body they were made for:
 * four from an X-M5, seven from most others. Restoring one onto a different body writes only the
 * slots both have. Composed sets can also skip slots, such as C1, C3 and C5. A 7-slot set on an X-M5 writes C1 to C4 and skips C5 to C7; a 4-slot set on a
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

/** Names slots the way a person would: "C1 to C7", "C1, C3 and C5", or "C1 to C3 and C6". */
internal fun slotNames(labels: List<String>): String {
    val runs = mutableListOf<MutableList<CameraSlot>>()
    CameraSlot.entries.filter { it.label in labels }.forEach { slot ->
        if (runs.lastOrNull()?.last()?.ordinal == slot.ordinal - 1) runs.last() += slot else runs += mutableListOf(slot)
    }
    val names = runs.flatMap { run ->
        if (run.size >= 3) listOf("${run.first().label} to ${run.last().label}") else run.map { it.label }
    }
    return if (names.size <= 1) names.firstOrNull().orEmpty() else names.dropLast(1).joinToString() + " and " + names.last()
}
