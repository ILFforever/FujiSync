package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.data.usb.PropertyWriteOutcome
import com.ilfforever.fujisync.domain.model.FujiPropertyCode

/**
 * What to do about a refused Dynamic Range or D Range Priority, or null when neither was refused.
 *
 * The camera checks both against the ISO saved in the slot, which can't be read or set over USB, so
 * only the photographer can fix it. See "Dynamic Range needs enough ISO" in docs/CAPABILITY_GATING.md.
 */
internal fun isoAdvice(refused: List<PropertyWriteOutcome>): String? {
    val (setting, iso) = refused.mapNotNull { it.isoRequirement() }.maxByOrNull { it.second } ?: return null
    return "$setting usually needs ISO $iso or higher. On the camera, set this slot's ISO to Auto or $iso+, " +
        "then write the recipe again."
}

/** The setting as the recipe page words it, and the lowest ISO that allows it. */
private fun PropertyWriteOutcome.isoRequirement(): Pair<String, Int>? = when (property) {
    FujiPropertyCode.DynamicRange -> when (value) {
        200 -> "DR200%" to 320
        400 -> "DR400%" to 640
        else -> null
    }
    FujiPropertyCode.DRangePriority -> when (value) {
        1 -> "D Range Priority Weak" to 320
        2 -> "D Range Priority Strong" to 640
        32768 -> "D Range Priority Auto" to 320
        else -> null
    }
    else -> null
}
