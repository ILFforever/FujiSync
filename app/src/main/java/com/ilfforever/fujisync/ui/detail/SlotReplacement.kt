package com.ilfforever.fujisync.ui.detail

import com.ilfforever.fujisync.ui.model.RecipeUiModel

/**
 * What a write to a camera slot will replace: the incoming recipe, the slot, and the recipe the
 * slot holds now. One source for the "what replaces what" line on the Sync to camera sheet and the
 * confirm dialog, so both always say the same thing.
 */
data class SlotReplacement(
    val slot: String,
    val incomingName: String,
    /** Name of the recipe on the camera now; null when the slot is unnamed or hasn't been read. */
    val currentName: String?,
    /** False when the camera's slots haven't been read, so nothing is known about what's there. */
    val slotRead: Boolean,
) {
    /** One piece of the sentence; [isName] marks a recipe name the UI may lift. */
    data class Segment(val text: String, val isName: Boolean = false)

    /** "Tidewash Neg" · " will replace " · "Fujicolor Superia" · " in C4." */
    fun segments(): List<Segment> = buildList {
        add(Segment(incomingName, isName = true))
        when {
            currentName != null -> {
                add(Segment(" will replace "))
                add(Segment(currentName, isName = true))
                add(Segment(" in $slot."))
            }
            slotRead -> add(Segment(" will replace the unnamed recipe in $slot."))
            else -> add(Segment(" will go into $slot."))
        }
    }

    /** Plain sentence, e.g. "Tidewash Neg will replace Fujicolor Superia in C4." */
    fun text(): String = segments().joinToString("") { it.text }
}

fun slotReplacement(slot: String, incoming: RecipeUiModel, current: RecipeUiModel?): SlotReplacement =
    SlotReplacement(
        slot = slot,
        incomingName = incoming.name.trim().ifEmpty { "Untitled recipe" },
        currentName = slotRecipeName(current?.name, slot),
        slotRead = current != null,
    )

/** The camera fills a blank slot name with the slot code ("C3"), so treat that as no name. */
internal fun slotRecipeName(name: String?, slot: String): String? =
    name?.trim()?.takeIf { it.isNotEmpty() && !it.equals(slot, ignoreCase = true) }
