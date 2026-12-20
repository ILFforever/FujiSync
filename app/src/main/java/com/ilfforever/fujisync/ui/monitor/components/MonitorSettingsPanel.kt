package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.PopupSheetHeader
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * The frame of the Monitor settings: the popup header with its close button, the group names as plain words (the
 * open one in gold), then the open group's rows, which scroll on their own.
 */
@Composable
internal fun ColumnScope.MonitorSettingsPanel(
    groups: List<MonitorSettingsGroup>,
    open: MonitorSettingsGroup,
    onOpen: (MonitorSettingsGroup) -> Unit,
    onDone: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    PopupSheetHeader(
        label = "Live view",
        title = "Monitor settings",
        line = null,
        onClose = onDone,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp),
    )
    // Five groups can be wider than a phone held upright, so the names scroll sideways.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 10.dp, end = 10.dp, top = 4.dp),
    ) {
        groups.forEach { group ->
            val on = group == open
            Text(
                text = group.label,
                fontFamily = SansFamily,
                fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                fontSize = 15.sp,
                color = if (on) Gold else TextMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .selectable(selected = on, role = Role.Tab, onClick = { onOpen(group) })
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            )
        }
    }
    // Each group starts at its top.
    key(open) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            content = content,
        )
    }
}
