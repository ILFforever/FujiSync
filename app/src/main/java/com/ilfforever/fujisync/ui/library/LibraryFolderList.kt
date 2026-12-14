package com.ilfforever.fujisync.ui.library

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.library.components.LibraryFolderGridItem
import com.ilfforever.fujisync.ui.library.components.LibraryFolderHint
import com.ilfforever.fujisync.ui.library.components.LibraryFolderRow
import com.ilfforever.fujisync.ui.model.LibraryGroupStyle

/**
 * The folder list rows, with their staggered entrance. [selectedId] marks the folder shown
 * in the right pane on wide tablets; it is null on phones.
 */
internal fun LazyListScope.libraryFolderRows(
    entries: List<LibraryFolderGridItem>,
    groupStyles: Map<String, LibraryGroupStyle>,
    entranceRun: Int,
    enteredIds: MutableSet<String>,
    selectedId: String?,
    onOpen: (String) -> Unit,
    onOpenEditor: (String) -> Unit,
) {
    items(entries.size, key = { idx -> "group-row-${entries[idx].group.id}" }) { idx ->
        val item = entries[idx]
        val group = item.group
        key(group.id, entranceRun) {
            LibraryFolderRow(
                label = group.name,
                count = item.count,
                style = groupStyles[group.id] ?: LibraryGroupStyle(),
                sims = item.recipes.map { it.sim },
                isFirst = idx == 0,
                isLast = idx == entries.lastIndex,
                entranceIndex = idx,
                entranceRun = entranceRun,
                alreadyEntered = group.id in enteredIds,
                onEntered = { enteredIds.add(group.id) },
                modifier = Modifier.padding(top = if (idx == 0) 8.dp else 0.dp),
                selected = group.id == selectedId,
                onOpen = { onOpen(group.id) },
                onOpenEditor = { onOpenEditor(group.id) },
            )
        }
    }
    if (entries.isNotEmpty()) {
        item(key = "group-row-hint") { LibraryFolderHint() }
    }
}
