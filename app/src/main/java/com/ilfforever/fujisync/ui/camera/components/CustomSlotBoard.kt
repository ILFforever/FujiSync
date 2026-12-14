package com.ilfforever.fujisync.ui.camera.components

import com.ilfforever.fujisync.ui.theme.BorderStrong
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.FilmSimBadgeImage
import com.ilfforever.fujisync.ui.components.IconArrowDown
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val BoardShape = RoundedCornerShape(16.dp)

// Nested radius: the panel's 16 minus its 10 padding, so inner corners stay concentric.
private val TileShape = RoundedCornerShape(6.dp)
private val SaveAllOutline: Color get() = BorderStrong

/** The camera's slots as tiles on one panel (C1 to C4 on an X-M5, C1 to C7 on most bodies), with Save all in the last cell. */
@Composable
internal fun CustomSlotBoard(
    slots: List<RecipeUiModel>,
    selectedSlotIdx: Int,
    onSelectSlot: (Int) -> Unit,
    onSaveAllToLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(BoardShape)
            .background(PanelLow)
            .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(text = "Custom slots")
            Text(text = "${slots.size} loaded", fontFamily = SansFamily, fontSize = 13.sp, color = TextMuted)
        }
        val firstRow = slots.take(4)
        val secondRow = slots.drop(4).take(3)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                firstRow.forEachIndexed { idx, slot ->
                    SlotTile(recipe = slot, active = idx == selectedSlotIdx, onClick = { onSelectSlot(idx) }, modifier = Modifier.weight(1f))
                }
                repeat(4 - firstRow.size) { Spacer(Modifier.weight(1f)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                secondRow.forEachIndexed { localIdx, slot ->
                    val idx = localIdx + 4
                    SlotTile(recipe = slot, active = idx == selectedSlotIdx, onClick = { onSelectSlot(idx) }, modifier = Modifier.weight(1f))
                }
                repeat(3 - secondRow.size) { Spacer(Modifier.weight(1f)) }
                SaveAllTile(onClick = onSaveAllToLibrary, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SlotTile(
    recipe: RecipeUiModel,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(60.dp)
            .clip(TileShape)
            .background(PanelHigh)
            .border(1.dp, if (active) Gold else PanelHigh, TileShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
    ) {
        FilmSimBadgeImage(sim = recipe.sim, size = 24.dp, modifier = Modifier.align(Alignment.TopEnd))
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = recipe.slot,
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = Gold,
            )
            Text(
                text = recipe.name,
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = if (active) TextPrimary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SaveAllTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(60.dp)
            .clip(TileShape)
            .border(1.dp, SaveAllOutline, TileShape)
            .clickable(onClickLabel = "Save all slots to Library", onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(IconArrowDown, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
        Text(
            text = "Save all",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            color = Gold,
        )
    }
}
