package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.components.NameField
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics

/**
 * Names a new, empty folder: the same field and button as the rename popup.
 * [onCreate] runs once the popup has slid away; [onDismiss] runs when it is closed instead.
 */
@Composable
internal fun NewFolderSheet(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var created by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val view = LocalView.current
    val canCreate = name.isNotBlank()

    PopupSheet(
        label = "New folder",
        onDismiss = { created?.let(onCreate) ?: onDismiss() },
    ) { sheet ->
        fun create() {
            if (!canCreate || created != null) return
            created = name.trim()
            FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
            sheet.dismiss(playHaptic = false)
        }
        NameField(
            caption = "Folder name",
            value = name,
            onValueChange = { name = it },
            onDone = ::create,
            autoFocus = true,
            modifier = Modifier.padding(top = 20.dp),
        )
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(label = "Create folder", enabled = canCreate, onClick = ::create)
    }
}
