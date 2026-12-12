package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconImage
import com.ilfforever.fujisync.ui.components.IconLink
import com.ilfforever.fujisync.ui.components.IconShutter
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val ToolTileHeight = 124.dp
private val FaintCounter = Color(0xFF3A3531)

/** Picture tile for Profile's Tools: a small drawing on top, the title and a line under it. */
@Composable
private fun ToolTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    picture: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .height(ToolTileHeight)
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        picture()
        Column {
            Text(text = title, fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp, color = TextPrimary)
            Text(text = subtitle, fontFamily = SansFamily, fontSize = 12.sp, lineHeight = 16.sp, color = TextMuted, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Composable
internal fun ShutterCountTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ToolTile(title = "Shutter count", subtitle = "Read actuations from a JPEG", onClick = onClick, modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Icon(IconShutter, contentDescription = null, tint = Gold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.weight(1f))
            Text(text = "000 000", fontFamily = MonoFamily, fontSize = 13.sp, letterSpacing = 1.sp, color = FaintCounter)
        }
    }
}

@Composable
internal fun SmartReferenceTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    ToolTile(title = "Smart reference", subtitle = "Tag a JPEG to a recipe", onClick = onClick, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(5.dp)).background(PanelHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(IconImage, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
            }
            Icon(IconLink, contentDescription = null, tint = TextDim, modifier = Modifier.padding(horizontal = 6.dp).size(16.dp))
            Box(
                modifier = Modifier.height(22.dp).clip(RoundedCornerShape(5.dp)).background(PanelHigh).padding(horizontal = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "Recipe", fontFamily = SansFamily, fontSize = 11.sp, color = TextPrimary)
            }
        }
    }
}
