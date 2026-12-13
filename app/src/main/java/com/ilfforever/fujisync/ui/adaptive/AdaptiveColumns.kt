package com.ilfforever.fujisync.ui.adaptive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Widest a two-column page grows before it stops and centres. */
val TwoColumnMaxWidth: Dp = 1040.dp

/**
 * Two columns side by side on wide tablets, one column stacked [first] then [second]
 * everywhere else. Use it for long forms whose sections stand on their own, so a 1280dp
 * screen shows twice as much instead of one stretched column.
 */
@Composable
fun AdaptiveColumns(
    modifier: Modifier = Modifier,
    gap: Dp = 24.dp,
    first: @Composable ColumnScope.() -> Unit,
    second: @Composable ColumnScope.() -> Unit,
) {
    if (LocalWindowWidthClass.current.supportsTwoPane) {
        Row(
            modifier = modifier.contentWidth(TwoColumnMaxWidth),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f), content = first)
            Column(modifier = Modifier.weight(1f), content = second)
        }
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            first()
            second()
        }
    }
}
