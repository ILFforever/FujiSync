package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.components.IconPlus
import com.ilfforever.fujisync.ui.components.NameField
import com.ilfforever.fujisync.ui.components.PanelButton

/**
 * The "New folder" button at the foot of the folder popups. A tap swaps it for a name
 * field and a Create folder button, so a folder can be made without leaving the popup.
 * Starts open when [startOpen] is true, as when there are no folders yet.
 */
@Composable
internal fun NewFolderControl(
    value: String,
    onValueChange: (String) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier,
    startOpen: Boolean = false,
) {
    var open by remember { mutableStateOf(startOpen) }
    Column(modifier = modifier.fillMaxWidth()) {
        if (!open) {
            PanelButton(
                label = "New folder",
                icon = IconPlus,
                onClick = { open = true },
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            NameField(
                caption = "Folder name",
                value = value,
                onValueChange = onValueChange,
                onDone = { if (value.isNotBlank()) onCreate() },
                autoFocus = !startOpen,
            )
            Spacer(Modifier.height(10.dp))
            PanelButton(
                label = "Create folder",
                icon = IconPlus,
                enabled = value.isNotBlank(),
                onClick = onCreate,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
