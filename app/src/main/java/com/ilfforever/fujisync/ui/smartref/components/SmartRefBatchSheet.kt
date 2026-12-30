package com.ilfforever.fujisync.ui.smartref.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.components.SheetNote
import com.ilfforever.fujisync.ui.components.SheetPanel
import com.ilfforever.fujisync.ui.model.DuplicateMatchKind
import com.ilfforever.fujisync.ui.smartref.SmartRefBatchReport
import com.ilfforever.fujisync.ui.smartref.SmartRefBatchUiState
import com.ilfforever.fujisync.ui.smartref.SmartRefPhoto

/**
 * The batch's one popup: every photo under the recipe it matched, then, once added, what
 * happened. It stays the same sheet across both so it does not slide away and back.
 */
@Composable
internal fun SmartRefBatchSheet(
    state: SmartRefBatchUiState,
    onToggle: (SmartRefPhoto) -> Unit,
    onAdd: () -> Unit,
    onClose: () -> Unit,
) {
    val review = state as? SmartRefBatchUiState.Review
    val report = (state as? SmartRefBatchUiState.Done)?.report
    PopupSheet(
        label = "Smart reference",
        title = if (report != null) reportTitle(report) else review?.let(::reviewTitle),
        line = if (review != null && review.groups.isNotEmpty()) "Tap a photo to leave it out." else null,
        dismissible = review?.adding != true,
        onDismiss = onClose,
    ) { sheet ->
        when {
            review != null -> ReviewBody(review, onToggle, onAdd, onDone = { sheet.dismiss() })
            report != null -> {
                reportNotes(report).forEach { SheetNote(text = it, modifier = Modifier.padding(top = 8.dp)) }
                Spacer(Modifier.height(20.dp))
                PrimaryCTA(label = "Done", onClick = { sheet.dismiss() })
            }
        }
    }
}

@Composable
private fun ColumnScope.ReviewBody(
    review: SmartRefBatchUiState.Review,
    onToggle: (SmartRefPhoto) -> Unit,
    onAdd: () -> Unit,
    onDone: () -> Unit,
) {
    Spacer(Modifier.height(8.dp))
    review.groups.forEach { group ->
        val matchWord = if (group.match.kind == DuplicateMatchKind.ExactSettings) "exact match" else "close match"
        SheetPanel(modifier = Modifier.padding(top = 10.dp)) {
            SmartRefGroupHeader(title = group.recipe.name, subtitle = "${group.recipe.sim} · $matchWord")
            SmartRefPhotoStrip(photos = group.photos, onToggle = onToggle)
        }
    }
    LeftOut(
        label = "No matching recipe",
        note = "Pick one on its own to make a new recipe.",
        photos = review.unmatched,
    )
    LeftOut(
        label = "No recipe in the photo",
        note = "Edited copies lose it. Use the original JPEG.",
        photos = review.unreadable,
    )
    Spacer(Modifier.height(20.dp))
    if (review.groups.isEmpty()) {
        PrimaryCTA(label = "Done", onClick = onDone)
    } else {
        val count = review.includedCount
        PrimaryCTA(
            label = if (review.adding) "Adding…" else "Add ${photoCount(count)}",
            onClick = onAdd,
            busy = review.adding,
            enabled = count > 0 && !review.adding,
        )
    }
}

/** Photos that will not be added, and why. */
@Composable
private fun LeftOut(label: String, note: String, photos: List<SmartRefPhoto>) {
    if (photos.isEmpty()) return
    Column {
        SectionLabel(text = label, modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 8.dp))
        SheetPanel { SmartRefPhotoStrip(photos = photos, onToggle = null) }
        SheetNote(text = note, modifier = Modifier.padding(top = 8.dp))
    }
}

private fun photoCount(count: Int) = if (count == 1) "1 photo" else "$count photos"

private fun recipeCount(count: Int) = if (count == 1) "1 recipe" else "$count recipes"

private fun reviewTitle(review: SmartRefBatchUiState.Review): String {
    val matched = review.groups.sumOf { it.photos.size }
    return if (matched == 0) "No matches" else "${photoCount(matched)}, ${recipeCount(review.groups.size)}"
}

private fun reportTitle(report: SmartRefBatchReport): String =
    if (report.added == 0) "Nothing added" else "${photoCount(report.added)} added to ${recipeCount(report.recipes)}"

/** One line for each kind of photo that was included but not added. */
internal fun reportNotes(report: SmartRefBatchReport): List<String> = buildList {
    if (report.alreadyThere > 0) {
        add("${photoCount(report.alreadyThere)} already on ${if (report.alreadyThere == 1) "its recipe" else "their recipes"}.")
    }
    if (report.noRoom > 0) {
        val full = report.fullRecipes.joinToString(", ")
        add("${photoCount(report.noRoom)} left out. No room on $full. You can raise the photo limit in Settings.")
    }
    if (report.failed > 0) add("${photoCount(report.failed)} couldn't be copied.")
}
