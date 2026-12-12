package com.ilfforever.fujisync.ui.transfer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.FilmSimBadgeImage
import com.ilfforever.fujisync.ui.components.IconPencilLine
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Transfer's lead card. Creating a recipe is the main way in, so it gets the biggest card,
 * pictured as a half-filled recipe card tilted off the right edge.
 */
@Composable
internal fun TransferCreateCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .clickable(onClick = onClick),
    ) {
        MiniRecipeCard(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 16.dp, y = 16.dp)
                .width(186.dp)
                .rotate(-4f),
        )
        Icon(
            IconPencilLine,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 18.dp).size(24.dp),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 16.dp, end = 170.dp),
        ) {
            Text(
                text = "Create a recipe",
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.4).sp,
                color = TextPrimary,
            )
            Text(
                text = "Start from scratch in the editor",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
                modifier = Modifier.padding(top = 5.dp),
            )
        }
    }
}

/** A drawing of a recipe card mid-edit: name with a caret, settings grid half filled. */
@Composable
private fun MiniRecipeCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(PanelHigh)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilmSimBadgeImage(sim = "Classic Neg.", size = 14.dp)
            Spacer(Modifier.width(6.dp))
            Text(text = "CLASSIC NEG.", fontFamily = SansFamily, fontSize = 8.5.sp, letterSpacing = 1.6.sp, color = TextMuted)
        }
        Row(modifier = Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = "New recipe", fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp, color = TextPrimary)
            Spacer(Modifier.width(2.dp))
            Box(Modifier.width(2.dp).height(18.dp).background(Gold))
        }
        Column(
            modifier = Modifier
                .padding(top = 8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Bg),
        ) {
            Row {
                MiniCell("DR", "400%", first = true)
                MiniCell("Grain", "Weak")
                MiniCell("Chrome", null)
                MiniCell("FX Blue", null)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Border))
            Row {
                MiniCell("Shadow", "−1", first = true)
                MiniCell("Color", "+2")
                MiniCell("High", null)
                MiniCell("Clarity", null)
            }
        }
    }
}

@Composable
private fun RowScope.MiniCell(label: String, value: String?, first: Boolean = false) {
    Row(modifier = Modifier.weight(1f)) {
        if (!first) Box(Modifier.width(1.dp).height(30.dp).background(Border))
        Column(modifier = Modifier.padding(start = 5.dp, top = 5.dp, bottom = 4.dp)) {
            Text(text = label.uppercase(), fontFamily = SansFamily, fontSize = 7.sp, letterSpacing = 0.6.sp, color = TextMuted, maxLines = 1)
            Text(
                text = value ?: "—",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = if (value != null) TextPrimary else TextDim,
                maxLines = 1,
            )
        }
    }
}
