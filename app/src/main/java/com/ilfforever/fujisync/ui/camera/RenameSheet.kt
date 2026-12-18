package com.ilfforever.fujisync.ui.camera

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

/** Renames a saved backup set. Opened from the restore popup. */
@Composable
internal fun RenameSheet(
    currentLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    /** One line under the field, such as when the set was saved. */
    hint: String? = null,
) {
    var label by remember { mutableStateOf(currentLabel) }
    val context = LocalContext.current
    val view = LocalView.current
    val canSave = label.trim().isNotBlank()
    // Set on Save and handed over once the sheet has slid away, like the other popups.
    var saved by remember { mutableStateOf<String?>(null) }

    PopupSheet(
        label = "Rename set",
        onDismiss = { saved?.let(onConfirm) ?: onDismiss() },
    ) { sheet ->
        fun save() {
            if (!canSave || saved != null) return
            FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
            saved = label.trim()
            sheet.dismiss(playHaptic = false)
        }
        NameField(
            caption = "Set name",
            value = label,
            onValueChange = { label = it },
            onDone = ::save,
            hint = hint,
            modifier = Modifier.padding(top = 20.dp),
        )
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(label = "Save", enabled = canSave, onClick = ::save)
    }
}
