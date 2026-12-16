package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.components.IconEdit
import com.ilfforever.fujisync.ui.components.IconRefresh
import com.ilfforever.fujisync.ui.components.IconTrash
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.SheetActionRow
import com.ilfforever.fujisync.ui.components.SheetNote
import com.ilfforever.fujisync.ui.components.SheetPanel
import com.ilfforever.fujisync.ui.components.SheetPanelDivider
import com.ilfforever.fujisync.ui.theme.Danger

/**
 * What can be done to a saved camera: rename it, go back to the model name, or remove it.
 * [model] is null when it isn't known, which hides the model name choice. The picked
 * choice runs once the popup has slid away; [onDismiss] runs when it is closed instead.
 */
@Composable
internal fun CameraActionSheet(
    name: String,
    model: String?,
    onRename: () -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pick by remember { mutableStateOf<(() -> Unit)?>(null) }
    val modelName = model?.takeIf { it.isNotBlank() }
    val canReset = modelName != null && modelName != name

    PopupSheet(
        label = "Camera",
        title = name,
        line = modelName?.takeIf { it != name },
        onDismiss = { pick?.invoke() ?: onDismiss() },
    ) { sheet ->
        fun choose(action: () -> Unit) {
            if (pick != null) return
            pick = action
            sheet.dismiss()
        }
        SheetPanel(modifier = Modifier.padding(top = 18.dp)) {
            SheetActionRow(label = "Rename", icon = IconEdit, onClick = { choose(onRename) })
            if (canReset) {
                SheetPanelDivider()
                SheetActionRow(
                    label = "Use the model name",
                    icon = IconRefresh,
                    value = modelName,
                    onClick = { choose(onReset) },
                )
            }
            SheetPanelDivider()
            SheetActionRow(label = "Remove camera", icon = IconTrash, color = Danger, onClick = { choose(onDelete) })
        }
        SheetNote(
            text = "Removing it keeps your library recipes and slot backups.",
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
