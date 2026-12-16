package com.ilfforever.fujisync.ui.model

/** One setting that is not the same in two recipes: its name and both values. */
data class SettingDifference(
    val label: String,
    val before: String,
    val after: String,
)

/**
 * The settings that differ between a library recipe ([before]) and a recipe that is coming
 * in ([after]), from the camera or from a photo. The film simulation comes first, then the
 * effects, tone and white balance rows in the order the library recipe lists them. A
 * setting that only one side has shows "Not set" on the other.
 */
fun recipeDifferences(before: LibraryRecipeUiModel, after: RecipeUiModel): List<SettingDifference> {
    val out = mutableListOf<SettingDifference>()
    if (before.sim != after.sim) out += SettingDifference("Film simulation", before.sim, after.sim)
    val sections = listOf(
        before.effects to after.effects,
        before.tone to after.tone,
        before.wb to after.wb,
    )
    for ((old, new) in sections) {
        for (key in (old.keys + new.keys).distinct()) {
            val a = old[key]
            val b = new[key]
            if (a != b) out += SettingDifference(key, a ?: NOT_SET, b ?: NOT_SET)
        }
    }
    return out
}

private const val NOT_SET = "Not set"
