package com.ilfforever.fujisync.domain.model

/**
 * How many custom setting banks (C1..Cn) a body has. Most X-series bodies have C1 to C7; the ones
 * below stop at C4, per Fujifilm's own owner's manuals ("C1 (CUSTOM 1) through C4 (CUSTOM 4)"):
 *  - X-M5:  fujifilm-dsc.com/en/manual/x-m5/taking_photo/shooting_mode/
 *  - X-S20: fujifilm-dsc.com/en-int/manual/x-s20/taking_photo/shooting_mode/
 *  - X-S10: app.fujifilm-dsc.com/en/manual/x-s10/menu_shooting/image_quality_setting/
 *
 * Only add a body here with a manual page to back it. Anything not listed gets C1 to C7, which is
 * what the app assumed for every body before this existed.
 */
private val FourSlotModels = listOf(
    "X-M5" to "XM5",
    "X-S20" to "XS20",
    "X-S10" to "XS10",
)

const val DEFAULT_CUSTOM_SLOT_COUNT = 7

/** Number of custom slots on [model] (the PTP DeviceInfo model string, e.g. "X-M5"). */
fun customSlotCount(model: String): Int =
    if (FourSlotModels.any { (dashed, plain) -> model.contains(dashed, ignoreCase = true) || model.contains(plain, ignoreCase = true) }) 4
    else DEFAULT_CUSTOM_SLOT_COUNT

/** The slots FujiSync may read or write on [model]. Never touch a slot outside this list. */
fun customSlotsFor(model: String): List<CameraSlot> = CameraSlot.entries.take(customSlotCount(model))

/** "C1–C4" style range for copy; [separator] lets older labels keep their plain hyphen. */
fun slotRangeLabel(count: Int, separator: String = "–"): String =
    if (count <= 1) "C1" else "C1${separator}C${count.coerceAtMost(CameraSlot.entries.size)}"
