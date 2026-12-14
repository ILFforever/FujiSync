package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The frame of the Monitor settings: the title and Done, the group names as plain words (the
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
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Monitor settings",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "DONE",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 2.4.sp,
            color = TextPrimary,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClickLabel = "Close Monitor settings", onClick = onDone)
                .padding(12.dp),
        )
    }
    Row(modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 4.dp)) {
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
