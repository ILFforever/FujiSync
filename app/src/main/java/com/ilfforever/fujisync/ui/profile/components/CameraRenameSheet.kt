package com.ilfforever.fujisync.ui.profile.components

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
 * Gives a camera a new nickname: the same field and button as the recipe rename popup.
 * [onSave] runs once the popup has slid away; [onDismiss] runs when it is closed instead.
 */
@Composable
internal fun CameraRenameSheet(
    currentName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember(currentName) { mutableStateOf(currentName) }
    var saved by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val view = LocalView.current
    val canSave = draft.isNotBlank()

    PopupSheet(
        label = "Rename camera",
        onDismiss = { saved?.let(onSave) ?: onDismiss() },
    ) { sheet ->
        fun save() {
            if (!canSave || saved != null) return
            saved = draft.trim()
            FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
            sheet.dismiss(playHaptic = false)
        }
        NameField(
            caption = "Camera name",
            value = draft,
            onValueChange = { draft = it },
            onDone = ::save,
            hint = "It shows on Profile and on the camera page.",
            autoFocus = true,
            modifier = Modifier.padding(top = 20.dp),
        )
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(label = "Save name", enabled = canSave, onClick = ::save)
    }
}
