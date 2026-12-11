package com.ilfforever.fujisync.ui.detail

import com.ilfforever.fujisync.ui.model.RecipeUiModel

/**
 * What a write to a camera slot will replace: the incoming recipe, the slot, and the recipe the
 * slot holds now. Used to word the confirm step before writing, so it names both recipes rather
 * than "the current recipe".
 */
data class SlotReplacement(
    val slot: String,
    val incomingName: String,
    /** Name of the recipe on the camera now; null when the slot is unnamed or hasn't been read. */
    val currentName: String?,
    /** Film simulation on the camera now, to tell apart two slots with similar names. */
    val currentSim: String?,
    val slotRead: Boolean,
) {
    /** True when the slot already holds a recipe of the same name (likely an update). */
    val sameName: Boolean
        get() = currentName != null && currentName.equals(incomingName, ignoreCase = true)

    /** Confirm-dialog body, e.g. `"Kodachrome 64" will replace "Reala Street" (Reala Ace) in C3.` */
    fun confirmText(): String {
        val incoming = "\"$incomingName\""
        val simSuffix = currentSim?.let { " ($it)" }.orEmpty()
        return when {
            !slotRead -> "$incoming will be written to $slot."
            currentName == null -> "$incoming will replace the unnamed recipe$simSuffix in $slot."
            sameName -> "$incoming will replace the recipe of the same name$simSuffix in $slot."
            else -> "$incoming will replace \"$currentName\"$simSuffix in $slot."
        }
    }
}

fun slotReplacement(slot: String, incoming: RecipeUiModel, current: RecipeUiModel?): SlotReplacement {
    // The camera mapper falls back to the slot label ("C3") for a blank name, so treat that as unnamed.
    val currentName = current?.name?.trim()
        ?.takeIf { it.isNotEmpty() && !it.equals(slot, ignoreCase = true) }
    return SlotReplacement(
        slot = slot,
        incomingName = incoming.name.trim().ifEmpty { "Untitled recipe" },
        currentName = currentName,
        currentSim = current?.sim?.trim()?.takeIf { it.isNotEmpty() },
        slotRead = current != null,
    )
}
