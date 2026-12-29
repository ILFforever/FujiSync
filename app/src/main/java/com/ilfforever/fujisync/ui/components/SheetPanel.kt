package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow

/**
 * The lifted panel that holds rows inside a popup: one tone up from the sheet, rounded,
 * with a little inset so pressed rows keep their own rounded edge.
 */
@Composable
internal fun SheetPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PanelLow)
            .padding(4.dp),
        content = content,
    )
}

/** The hairline between two rows of a [SheetPanel]. */
@Composable
internal fun SheetPanelDivider() {
    Box(Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(1.dp).background(Border))
}
