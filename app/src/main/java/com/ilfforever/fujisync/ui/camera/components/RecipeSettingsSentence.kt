package com.ilfforever.fujisync.ui.camera.components

import com.ilfforever.fujisync.ui.model.RecipeUiModel

/**
 * The recipe's non-default settings as one plain sentence, for the slot sheet's peek
 * ("DR auto, grain strong large, color chrome strong, highlight +4"). Falls back to the
 * short summary strings for recipes that carry no detailed settings.
 */
internal fun recipeSettingsSentence(recipe: RecipeUiModel): String {
    fun value(map: Map<String, String>, key: String): String? =
        map[key]?.trim()?.takeUnless { it.isEmpty() || it == "—" || it == "Off" }

    fun tone(key: String): String? =
        value(recipe.tone, key)?.takeUnless { it == "0" || it == "±0" || it == "+0" || it == "0.0" }

    val parts = buildList {
        val drp = value(recipe.effects, "D Range Priority")
        if (drp != null) {
            add("D range priority ${drp.lowercase()}")
        } else {
            value(recipe.effects, "Dynamic Range")?.let { dr ->
                add("DR " + dr.removePrefix("DR").trim().lowercase())
            }
        }
        value(recipe.effects, "Grain Effect")?.let { add("grain ${it.lowercase()}") }
        value(recipe.effects, "Color Chrome")?.let { add("color chrome ${it.lowercase()}") }
        value(recipe.effects, "Color Chrome FX Blue")?.let { add("FX blue ${it.lowercase()}") }
        tone("Highlight Tone")?.let { add("highlight $it") }
        tone("Shadow Tone")?.let { add("shadow $it") }
        tone("Color")?.let { add("color $it") }
        tone("Clarity")?.let { add("clarity $it") }
    }
    if (parts.isEmpty()) return recipe.pills.joinToString(", ") { it.lowercase() }.replaceFirstChar { it.uppercase() }
    return parts.joinToString(", ").replaceFirstChar { it.uppercase() }
}
