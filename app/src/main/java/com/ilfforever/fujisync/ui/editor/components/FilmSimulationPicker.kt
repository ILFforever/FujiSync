package com.ilfforever.fujisync.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.FilmSimBadgeImage
import com.ilfforever.fujisync.ui.editor.filmSimFamilies
import com.ilfforever.fujisync.ui.editor.filmSimFamilyFor
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Film simulation family as underlined text tabs, then the family's sims as tiles.
 * The chosen sim gets a gold border.
 */
@Composable
internal fun FilmSimulationPicker(
    selected: String,
    selectedFamily: String,
    onFamilySelect: (String) -> Unit,
    onSelect: (String) -> Unit,
) {
    val family = filmSimFamilies.firstOrNull { it.label == selectedFamily } ?: filmSimFamilyFor(selected)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        filmSimFamilies.forEach { item ->
            val active = item.label == family.label
            Column(
                modifier = Modifier
                    .clickable { onFamilySelect(item.label) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = item.label,
                    fontFamily = SansFamily,
                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                    fontSize = 14.sp,
                    color = if (active) TextPrimary else TextMuted,
                    maxLines = 1,
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(if (active) 24.dp else 0.dp)
                        .height(2.dp)
                        .background(Gold),
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        family.sims.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { option ->
                    FilmSimTile(
                        sim = option,
                        active = option == selected,
                        onClick = { onSelect(option) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FilmSimTile(sim: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(PanelHigh)
            .border(if (active) 1.5.dp else 1.dp, if (active) Gold else Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilmSimBadgeImage(sim = sim, size = 20.dp)
        Text(
            text = sim,
            fontFamily = SansFamily,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 17.sp,
            color = if (active) TextPrimary else TextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
