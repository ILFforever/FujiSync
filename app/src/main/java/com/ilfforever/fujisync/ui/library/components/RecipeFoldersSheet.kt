package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.LibraryGroupUiModel
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * Which folders one recipe sits in: a check box per folder, toggled on tap. A new folder
 * can be named at the foot; [onCreateFolder] makes it, puts the recipe in it and closes,
 * after the popup has slid away. Done and every other close call [onClose].
 */
@Composable
internal fun RecipeFoldersSheet(
    recipe: LibraryRecipeUiModel,
    groups: List<LibraryGroupUiModel>,
    groupCounts: Map<String, Int>,
    newFolderName: String,
    onNewFolderNameChange: (String) -> Unit,
    onToggleFolder: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var creating by remember { mutableStateOf(false) }
    val inCount = groups.count { it.id in recipe.groupIds }

    PopupSheet(
        label = "Folders",
        title = recipe.name,
        line = when (inCount) {
            0 -> "Not in a folder"
            1 -> "In 1 folder"
            else -> "In $inCount folders"
        },
        onDismiss = { if (creating) onCreateFolder() else onClose() },
    ) { sheet ->
        Text(
            text = if (groups.isEmpty()) "No folders yet. Name one to put this recipe in it."
            else "A recipe can sit in more than one folder.",
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 16.dp, bottom = 10.dp),
        )
        if (groups.isNotEmpty()) {
            FolderPickPanel {
                groups.forEachIndexed { index, group ->
                    FolderPickRow(
                        name = group.name,
                        count = groupCounts[group.id] ?: 0,
                        end = if (group.id in recipe.groupIds) FolderRowEnd.Checked else FolderRowEnd.Unchecked,
                        divider = index > 0,
                        onClick = {
                            FujiHaptics.perform(context, view, FujiHapticEffect.Selection)
                            onToggleFolder(group.id)
                        },
                    )
                }
            }
        }
        NewFolderControl(
            value = newFolderName,
            onValueChange = onNewFolderNameChange,
            onCreate = {
                if (!creating && newFolderName.isNotBlank()) {
                    creating = true
                    FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
                    sheet.dismiss(playHaptic = false)
                }
            },
            startOpen = groups.isEmpty(),
            modifier = Modifier.padding(top = 12.dp),
        )
        Spacer(Modifier.height(16.dp))
        PrimaryCTA(label = "Done", onClick = { sheet.dismiss() })
    }
}
