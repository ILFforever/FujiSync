package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.model.SlotBackupSet
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val RowShape = RoundedCornerShape(10.dp)

/** The saved backup sets as rows on one panel; the picked set gets a gold edge and a check. */
@Composable
internal fun RestoreSetList(
    sets: List<SlotBackupSet>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PanelLow)
            .padding(4.dp),
    ) {
        if (sets.isEmpty()) {
            Text(
                text = "No saved sets yet. Back up your slots from the camera page first.",
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            )
        }
        sets.forEach { set ->
            RestoreSetRow(set = set, selected = set.meta.id == selectedId, onClick = { onSelect(set.meta.id) })
        }
    }
}

@Composable
private fun RestoreSetRow(set: SlotBackupSet, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RowShape)
            .background(if (selected) PanelHigh else Color.Transparent)
            .border(1.dp, if (selected) Gold else Color.Transparent, RowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = set.meta.label,
                fontFamily = SansFamily,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = if (selected) TextPrimary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Saved ${set.meta.savedAt} · ${set.slots.size} ${if (set.slots.size == 1) "slot" else "slots"}",
                fontFamily = SansFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextDim,
            )
        }
        if (selected) Icon(IconCheck, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
    }
}
