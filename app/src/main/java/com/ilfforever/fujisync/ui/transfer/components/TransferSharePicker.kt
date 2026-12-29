package com.ilfforever.fujisync.ui.transfer.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.SheetNote
import com.ilfforever.fujisync.ui.components.SheetPanel
import com.ilfforever.fujisync.ui.components.SheetPanelDivider
import com.ilfforever.fujisync.ui.components.SheetSearchField
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel

/**
 * Picks which library recipe to hand to the QR code and share card sheet. A search box above
 * the list narrows it by name or film simulation. The pick is handed over once the sheet has
 * slid away.
 */
@Composable
internal fun TransferSharePicker(
    recipes: List<LibraryRecipeUiModel>,
    onPick: (LibraryRecipeUiModel) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var query by rememberSaveable { mutableStateOf("") }
    var picked by remember { mutableStateOf<LibraryRecipeUiModel?>(null) }
    val shown = remember(recipes, query) { recipes.filter { it.matches(query.trim()) } }

    PopupSheet(
        label = "Share a recipe",
        title = "Pick a recipe",
        line = "It opens with its QR code and share card.",
        onDismiss = { picked?.let(onPick) ?: onDismiss() },
    ) { sheet ->
        if (recipes.isEmpty()) {
            SheetNote("Your library has no recipes yet.", modifier = Modifier.padding(top = 16.dp))
            return@PopupSheet
        }
        Spacer(Modifier.height(16.dp))
        SheetSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = "Search by name or film simulation",
            count = "${shown.size} of ${recipes.size}",
        )
        if (shown.isEmpty()) {
            SheetNote("No recipe matches \u201c${query.trim()}\u201d.", modifier = Modifier.padding(top = 14.dp))
            return@PopupSheet
        }
        Spacer(Modifier.height(12.dp))
        SheetPanel {
            shown.forEachIndexed { index, recipe ->
                if (index > 0) SheetPanelDivider()
                ShareRecipeRow(
                    recipe = recipe,
                    onClick = {
                        FujiHaptics.perform(context, view, FujiHapticEffect.Selection)
                        picked = recipe
                        sheet.dismiss(playHaptic = false)
                    },
                )
            }
        }
    }
}

private fun LibraryRecipeUiModel.matches(query: String): Boolean =
    query.isEmpty() || name.contains(query, ignoreCase = true) || sim.contains(query, ignoreCase = true)
