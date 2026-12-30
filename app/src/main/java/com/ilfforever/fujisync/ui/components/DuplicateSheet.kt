package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.model.DuplicateDialogState
import com.ilfforever.fujisync.ui.model.DuplicateMatchKind
import com.ilfforever.fujisync.ui.model.recipeDifferences
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Shown when a recipe being saved to the library is already there, or nearly. The library
 * recipe and the new one sit in one panel with a Differences row that opens on tap. Update
 * gives the library recipe the new settings and name; Save as a new recipe keeps both.
 * The picked action runs once the sheet has slid away.
 */
@Composable
fun DuplicateSheet(
    dialog: DuplicateDialogState,
    onSaveAsNew: () -> Unit,
    onUpdateExisting: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pick by remember { mutableStateOf<(() -> Unit)?>(null) }
    val existing = dialog.topMatch.libraryRecipe
    val incoming = dialog.incomingRecipe
    val differences = remember(existing, incoming) { recipeDifferences(existing, incoming) }
    val sameName = existing.name.trim().equals(incoming.name.trim(), ignoreCase = true)

    val (title, line) = when (dialog.topMatch.kind) {
        DuplicateMatchKind.ExactSettings ->
            "Same settings as ${existing.name}" to "Your library already has a recipe with these settings."
        DuplicateMatchKind.SameName ->
            "Name already used" to "Your library already has a recipe called ${existing.name}."
        DuplicateMatchKind.Similar ->
            "Looks like ${existing.name}" to "Your library has a recipe with nearly the same settings."
    }
    val note = if (sameName) {
        "Update keeps the library recipe and gives it these settings."
    } else {
        "Update keeps the library recipe and gives it these settings and this name."
    }

    PopupSheet(
        label = "Save to library",
        title = title,
        line = line,
        onDismiss = { pick?.invoke() ?: onDismiss() },
    ) { sheet ->
        fun choose(action: () -> Unit) {
            if (pick != null) return
            pick = action
            sheet.dismiss()
        }
        SheetPanel(modifier = Modifier.padding(top = 18.dp)) {
            RecipeLine(tag = "In library", name = existing.name, sim = existing.sim, strong = false)
            SheetPanelDivider()
            RecipeLine(tag = "New", name = incoming.name, sim = incoming.sim, strong = true)
            SheetPanelDivider()
            SheetDifferencesRow(differences = differences, beforeLabel = "In library", afterLabel = "New")
        }
        SheetNote(text = note, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(label = "Update ${existing.name}", onClick = { choose(onUpdateExisting) })
        PanelButton(
            label = "Save as a new recipe",
            onClick = { choose(onSaveAsNew) },
            icon = IconPlus,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
    }
}

@Composable
private fun RecipeLine(tag: String, name: String, sim: String, strong: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = tag, fontFamily = SansFamily, fontSize = 12.sp, color = TextDim, modifier = Modifier.width(64.dp))
        Text(
            text = name,
            fontFamily = SansFamily,
            fontSize = 15.sp,
            color = if (strong) TextPrimary else TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(text = sim, fontFamily = SansFamily, fontSize = 12.sp, color = TextDim, maxLines = 1)
    }
}
