package com.ilfforever.fujisync.ui.compare

import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.toPreset
import com.ilfforever.fujisync.ui.model.toUiModel

/**
 * Setting-by-setting comparison of what a camera slot holds now against a recipe that is about
 * to be written to it.
 *
 * Both sides are passed through the same mapper the write path uses
 * (`RecipeUiModel.toPreset` → `RecipePreset.toUiModel`), so the "incoming" column shows what the
 * camera will actually receive, not what the library entry happens to say. Values the camera
 * ignores (colour-only settings under a mono simulation, Dynamic Range while D Range Priority is
 * active) collapse to "—" on both sides instead of showing as false differences.
 */
enum class DiffSection(val label: String) {
    Recipe("Recipe"),
    Effects("Effects"),
    Tone("Tone"),
    WhiteBalance("White Balance"),
}

data class RecipeDiffRow(
    val section: DiffSection,
    val label: String,
    val current: String,
    val incoming: String,
) {
    val changed: Boolean get() = current != incoming
}

data class RecipeDiff(
    val rows: List<RecipeDiffRow>,
    /** True when there was no recipe on the camera side to compare against. */
    val currentMissing: Boolean = false,
) {
    val changedRows: List<RecipeDiffRow> get() = rows.filter { it.changed }

    /** Image settings that differ — the name is counted separately. */
    val settingsChanged: Int get() = changedRows.count { it.label != NAME_LABEL }

    val nameChanged: Boolean get() = rows.any { it.label == NAME_LABEL && it.changed }

    /** Nothing the camera would store differs, name included. */
    val identical: Boolean get() = !currentMissing && changedRows.isEmpty()

    companion object {
        const val NAME_LABEL = "Name"
        const val SIM_LABEL = "Film Simulation"
    }
}

/** Placeholder shown when one side has no value for a setting. */
const val DIFF_EMPTY = "—"

fun diffRecipes(current: RecipeUiModel?, incoming: RecipeUiModel): RecipeDiff {
    val inc = incoming.asWritten()
    val cur = current?.asWritten()

    val rows = buildList {
        add(row(DiffSection.Recipe, RecipeDiff.NAME_LABEL, cur?.name?.trim(), inc.name.trim()))
        add(row(DiffSection.Recipe, RecipeDiff.SIM_LABEL, cur?.sim, inc.sim))
        addAll(sectionRows(DiffSection.Effects, cur?.effects, inc.effects))
        addAll(sectionRows(DiffSection.Tone, cur?.tone, inc.tone))
        addAll(sectionRows(DiffSection.WhiteBalance, cur?.wb, inc.wb))
    }
    return RecipeDiff(rows = rows, currentMissing = current == null)
}

private fun row(section: DiffSection, label: String, current: String?, incoming: String?) =
    RecipeDiffRow(
        section = section,
        label = label,
        current = current?.takeIf { it.isNotBlank() } ?: DIFF_EMPTY,
        incoming = incoming?.takeIf { it.isNotBlank() } ?: DIFF_EMPTY,
    )

/** Union of both sides' keys, in the incoming recipe's order, then any keys only the camera has. */
private fun sectionRows(
    section: DiffSection,
    current: Map<String, String>?,
    incoming: Map<String, String>,
): List<RecipeDiffRow> {
    val keys = LinkedHashSet<String>().apply {
        addAll(incoming.keys)
        current?.keys?.let { addAll(it) }
    }
    return keys.map { key -> row(section, key, current?.get(key), incoming[key]) }
}

/**
 * Canonical form of a recipe as the camera would store it. The name is kept verbatim: the mapper
 * substitutes the slot label for a blank name, which would hide a real difference.
 */
private fun RecipeUiModel.asWritten(): RecipeUiModel {
    val canonical = toPreset(CameraSlot.C1).toUiModel()
    val drpActive = canonical.effects["D Range Priority"].let { it != null && it != "Off" }
    val effects = if (drpActive && canonical.effects.containsKey("Dynamic Range")) {
        canonical.effects + ("Dynamic Range" to DIFF_EMPTY)
    } else {
        canonical.effects
    }
    return canonical.copy(name = name, effects = effects)
}

/** Short uppercase status for a slot row or the compare header, e.g. "3 SETTINGS DIFFER". */
fun RecipeDiff.summaryLabel(): String = when {
    currentMissing -> "SLOT NOT READ"
    identical -> "MATCHES CAMERA"
    settingsChanged == 0 -> "NAME DIFFERS"
    settingsChanged == 1 -> "1 SETTING DIFFERS"
    else -> "$settingsChanged SETTINGS DIFFER"
}
