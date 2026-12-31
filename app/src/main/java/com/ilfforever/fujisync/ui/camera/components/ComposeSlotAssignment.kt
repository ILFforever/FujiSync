package com.ilfforever.fujisync.ui.camera.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.domain.model.slotRangeLabel
import com.ilfforever.fujisync.ui.camera.slotNames
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.IconClose
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The camera's custom slots (C1 to C7, or C1 to C4 on an X-M5) with the recipe picked for each, the
 * set name and the save button. Slots can stay empty: restoring the set leaves those alone.
 */
@Composable
internal fun ComposeSlotAssignment(
    label: String,
    onLabelChange: (String) -> Unit,
    slotLabels: List<String>,
    assignments: Map<Int, LibraryRecipeUiModel>,
    onSlotTap: (Int) -> Unit,
    onSlotClear: (Int) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(top = 18.dp, bottom = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "COMPOSE SET",
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    letterSpacing = 0.4.sp,
                    color = TextPrimary,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "FILL ANY OF ${slotRangeLabel(slotLabels.size)}",
                    fontFamily = MonoFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.3.sp,
                    color = TextDim,
                )
            }
            Text(
                text = "CANCEL",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.3.sp,
                color = Gold,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
            )
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "NAME",
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.5.sp,
            letterSpacing = 2.sp,
            color = TextDim,
        )
        Spacer(Modifier.height(8.dp))
        BasicTextField(
            value = label,
            onValueChange = onLabelChange,
            singleLine = true,
            cursorBrush = androidx.compose.ui.graphics.SolidColor(TextPrimary),
            textStyle = TextStyle(
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = TextPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ComposeControlBg)
                .border(1.dp, Gold, RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        )

        Spacer(Modifier.height(20.dp))
        Text(
            text = "SLOTS",
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.5.sp,
            letterSpacing = 2.sp,
            color = TextDim,
        )
        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Border, RoundedCornerShape(12.dp)),
        ) {
            slotLabels.forEachIndexed { idx, slotLabel ->
                val assigned = assignments[idx]
                if (idx > 0) {
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Border))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSlotTap(idx) }
                        .heightIn(min = 46.dp)
                        .padding(start = 16.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = slotLabel,
                        fontFamily = MonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        color = if (assigned != null) Gold else TextMuted,
                        modifier = Modifier.width(28.dp),
                    )
                    Text(
                        text = assigned?.name ?: "Leave as it is",
                        fontFamily = SansFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = if (assigned != null) TextPrimary else TextMuted,
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (assigned != null) {
                        Text(
                            text = assigned.sim,
                            fontFamily = MonoFamily,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            color = TextDim,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                    }
                    SlotRowAction(slotLabel, filled = assigned != null, onClear = { onSlotClear(idx) })
                }
            }
        }

        val empty = slotLabels.filterIndexed { idx, _ -> idx !in assignments }
        if (assignments.isNotEmpty() && empty.isNotEmpty()) {
            Text(
                text = "This set won't change ${slotNames(empty)} on the camera.",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp),
            )
        }
        Spacer(Modifier.height(22.dp))
        PrimaryCTA(
            label = if (assignments.isEmpty()) "Pick a recipe to save" else "Save set",
            enabled = assignments.isNotEmpty(),
            onClick = onSave,
        )
    }
}

/** A cross that empties a filled slot, or the chevron that says an empty one can be picked. */
@Composable
private fun SlotRowAction(slotLabel: String, filled: Boolean, onClear: () -> Unit) {
    if (filled) {
        IconButton(onClick = onClear, modifier = Modifier.size(44.dp)) {
            Icon(IconClose, contentDescription = "Empty $slotLabel", tint = TextMuted, modifier = Modifier.size(15.dp))
        }
    } else {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Icon(IconChevronRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
        }
    }
}
