package com.ilfforever.fujisync.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.model.SettingDifference
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * A "Differences" row for a [SheetPanel]: the count of settings that differ, or "None".
 * Tapping it opens the list under it, each setting with the [beforeLabel] value struck
 * through beside the [afterLabel] value. It can't open when nothing differs.
 */
@Composable
internal fun SheetDifferencesRow(
    differences: List<SettingDifference>,
    beforeLabel: String,
    afterLabel: String,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val canOpen = differences.isNotEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .then(if (canOpen) Modifier.clickable(role = Role.Button) { open = !open } else Modifier)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(IconFilter, contentDescription = null, tint = Gold, modifier = Modifier.size(17.dp))
        Text(text = "Differences", fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        Text(
            text = if (canOpen) differences.size.toString() else "None",
            fontFamily = SansFamily,
            fontSize = 13.sp,
            color = TextDim,
        )
        if (canOpen) {
            Icon(
                IconChevronRight,
                contentDescription = if (open) "Hide differences" else "Show differences",
                tint = TextDim,
                modifier = Modifier.size(16.dp).rotate(if (open) -90f else 90f),
            )
        }
    }

    AnimatedVisibility(visible = open && canOpen, enter = expandVertically(), exit = shrinkVertically()) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            SheetPanelDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, start = 12.dp, end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            ) {
                ColumnHead(beforeLabel, Modifier)
                ColumnHead(afterLabel, Modifier.width(ValueWidth), TextAlign.End)
            }
            differences.forEach { DifferenceLine(it) }
        }
    }
}

@Composable
private fun ColumnHead(text: String, modifier: Modifier, align: TextAlign = TextAlign.Start) {
    Text(text = text, fontFamily = SansFamily, fontSize = 11.sp, color = TextDim, textAlign = align, modifier = modifier)
}

@Composable
private fun DifferenceLine(difference: SettingDifference) {
    Row(
        modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = difference.label,
            fontFamily = SansFamily,
            fontSize = 14.sp,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = difference.before,
            fontFamily = SansFamily,
            fontSize = 13.sp,
            color = TextDim,
            textDecoration = TextDecoration.LineThrough,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = difference.after,
            fontFamily = SansFamily,
            fontSize = 14.sp,
            color = TextPrimary,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(ValueWidth),
        )
    }
}

private val ValueWidth = 84.dp
