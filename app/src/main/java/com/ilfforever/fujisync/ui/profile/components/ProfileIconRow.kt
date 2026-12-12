package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val OutlineColor = Color(0xFF2A2623)

/** One 54dp row: gold line icon, title with an optional hint under it, optional value, chevron. */
@Composable
internal fun ProfileIconRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    hint: String? = null,
    value: String? = null,
    showDivider: Boolean = false,
) {
    Column {
        if (showDivider) {
            Spacer(Modifier.fillMaxWidth().height(1.dp).background(Border))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clickable(onClick = onClick)
                .padding(start = 16.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 19.sp, color = TextPrimary)
                if (hint != null) {
                    Text(text = hint, fontFamily = SansFamily, fontSize = 12.sp, lineHeight = 16.sp, color = TextDim)
                }
            }
            if (value != null) {
                Text(text = value, fontFamily = SansFamily, fontSize = 13.sp, color = TextDim)
                Spacer(Modifier.width(6.dp))
            }
            Icon(IconChevronRight, contentDescription = null, tint = TextDim, modifier = Modifier.size(14.dp))
        }
    }
}

/** A panel that holds [ProfileIconRow]s. */
@Composable
internal fun ProfilePanel(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow),
    ) { content() }
}

/** A row with an outline instead of a fill, for the one thing that sits apart (Support). */
@Composable
internal fun ProfileOutlinedRow(
    icon: ImageVector,
    title: String,
    hint: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, OutlineColor, RoundedCornerShape(16.dp)),
    ) {
        ProfileIconRow(icon = icon, title = title, hint = hint, onClick = onClick)
    }
}
