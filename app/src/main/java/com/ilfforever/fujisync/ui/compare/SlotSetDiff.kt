package com.ilfforever.fujisync.ui.compare

import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.model.RecipeUiModel

/**
 * Slot-by-slot comparison of what the camera holds now (C1–C7) against a full set that could be
 * written over it, such as a slot backup about to be restored.
 *
 * Only slots the target set actually carries are compared, since a restore never touches the
 * others. Each slot is compared with [diffRecipes], so the same normalisation applies.
 */
data class SlotDiff(
    val slot: String,
    val diff: RecipeDiff,
) {
    val differs: Boolean get() = !diff.identical
}

data class SlotSetDiff(val slots: List<SlotDiff>) {
    val differingSlots: List<SlotDiff> get() = slots.filter { it.differs }

    /** Every compared slot already holds exactly what the set would write. */
    val matchesCamera: Boolean get() = slots.isNotEmpty() && differingSlots.isEmpty()

    fun forSlot(slot: String): SlotDiff? = slots.firstOrNull { it.slot == slot }

    /** Short uppercase status for a set row or header, e.g. "3 SLOTS DIFFER". */
    fun summaryLabel(): String = when {
        slots.isEmpty() -> "NO SLOTS"
        matchesCamera -> "ON CAMERA NOW"
        differingSlots.size == 1 -> "1 SLOT DIFFERS"
        else -> "${differingSlots.size} SLOTS DIFFER"
    }
}

fun diffSlotSets(camera: List<RecipeUiModel>, target: List<RecipeUiModel>): SlotSetDiff {
    val cameraBySlot = camera.associateBy { it.slot }
    val targetBySlot = target.associateBy { it.slot }
    val slots = CameraSlot.entries.mapNotNull { slot ->
        val incoming = targetBySlot[slot.label] ?: return@mapNotNull null
        SlotDiff(slot = slot.label, diff = diffRecipes(cameraBySlot[slot.label], incoming))
    }
    return SlotSetDiff(slots)
}
