package com.ilfforever.fujisync.ui.adaptive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.Border

/** Width of a list column plus its divider, for insetting overlays that fill the detail pane. */
fun detailPaneStart(listWidth: Dp = LibraryPaneWidth): Dp = listWidth + 1.dp

/**
 * A fixed-width list beside a detail pane, split by a hairline. Used on wide tablets for
 * Camera (slot board beside the open slot) and Library (recipes beside the open recipe).
 * The detail itself is usually drawn by an overlay inset by [detailPaneStart]; [detail]
 * fills the pane when nothing is open.
 */
@Composable
fun ListDetailRow(
    list: @Composable () -> Unit,
    detail: @Composable () -> Unit,
    listWidth: Dp = LibraryPaneWidth,
) {
    Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.width(listWidth).fillMaxHeight()) { list() }
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(Border),
        )
        Box(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            detail()
        }
    }
}
