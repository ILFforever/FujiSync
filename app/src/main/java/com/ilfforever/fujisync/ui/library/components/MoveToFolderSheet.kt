package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.model.LibraryGroupUiModel
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/** What the person picked in [MoveToFolderSheet], run once the popup has slid away. */
private sealed interface FolderPick {
    data class Existing(val groupId: String) : FolderPick
    data class New(val name: String) : FolderPick
}

/**
 * Adds the selected recipes to a folder: one tap on a folder does it. They stay in any
 * folder they are already in; "Take out of every folder" clears them, and a new folder
 * can be named at the foot. [onSelectGroup] gets "" for take out.
 */
@Composable
internal fun MoveToFolderSheet(
    selectedCount: Int,
    groups: List<LibraryGroupUiModel>,
    groupCounts: Map<String, Int>,
    onDismiss: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onCreateGroup: (String) -> Unit,
) {
    var draft by remember { mutableStateOf("") }
    var pick by remember { mutableStateOf<FolderPick?>(null) }
    val one = selectedCount == 1

    PopupSheet(
        label = "Add to folder",
        title = if (one) "1 recipe" else "$selectedCount recipes",
        onDismiss = {
            when (val picked = pick) {
                is FolderPick.Existing -> onSelectGroup(picked.groupId)
                is FolderPick.New -> onCreateGroup(picked.name)
                null -> onDismiss()
            }
        },
    ) { sheet ->
        fun choose(next: FolderPick) {
            if (pick != null) return
            pick = next
            sheet.dismiss(playHaptic = false)
        }
        Text(
            text = when {
                groups.isEmpty() -> "No folders yet. Name one to add ${if (one) "it" else "them"} to it."
                one -> "Tap a folder to add it there."
                else -> "Tap a folder to add them there."
            },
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
                        end = FolderRowEnd.Chevron,
                        divider = index > 0,
                        onClick = { choose(FolderPick.Existing(group.id)) },
                    )
                }
                FolderPickRow(
                    name = "Take out of every folder",
                    count = null,
                    end = FolderRowEnd.Nothing,
                    divider = true,
                    showIcon = false,
                    onClick = { choose(FolderPick.Existing("")) },
                )
            }
        }
        NewFolderControl(
            value = draft,
            onValueChange = { draft = it },
            onCreate = { if (draft.isNotBlank()) choose(FolderPick.New(draft.trim())) },
            startOpen = groups.isEmpty(),
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
