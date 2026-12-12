package com.ilfforever.fujisync.ui.detail.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val RowShape = RoundedCornerShape(10.dp)

/** One custom slot in the Sync to camera sheet: its code, what it holds now, and a check when picked. */
@Composable
internal fun SyncSlotRow(
    slot: String,
    recipeName: String?,
    sim: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RowShape)
            .border(1.5.dp, if (selected) Gold else Color.Transparent, RowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = slot,
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = if (selected) Gold else TextMuted,
            modifier = Modifier.width(26.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recipeName?.takeIf { it.isNotBlank() } ?: if (sim.isNullOrBlank()) "Not read" else "Unnamed",
                fontFamily = SansFamily,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = if (recipeName.isNullOrBlank()) TextDim else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!sim.isNullOrBlank()) {
                Text(text = sim, fontFamily = SansFamily, fontSize = 12.sp, lineHeight = 16.sp, color = TextDim, maxLines = 1)
            }
        }
        if (selected) {
            Icon(IconCheck, contentDescription = "Selected", tint = Gold, modifier = Modifier.size(16.dp))
        }
    }
}
