package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** A read-only list of slots on a lifted panel: gold slot name, recipe, film simulation. */
@Composable
internal fun SlotSummaryPanel(
    slots: List<RecipeUiModel>,
    modifier: Modifier = Modifier,
    rowHeight: Dp = 48.dp,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PanelLow)
            .padding(4.dp),
    ) {
        slots.forEach { slot -> SlotSummaryRow(slot.slot, slot.name, slot.sim, rowHeight) }
    }
}

@Composable
private fun SlotSummaryRow(slot: String, name: String, sim: String, height: Dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = slot,
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = Gold,
            modifier = Modifier.width(24.dp),
        )
        Text(
            text = name,
            fontFamily = SansFamily,
            fontSize = 15.sp,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(text = sim, fontFamily = SansFamily, fontSize = 12.sp, color = TextDim, maxLines = 1)
    }
}
