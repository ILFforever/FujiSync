package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * One tappable choice in a [SheetPanel]: an icon, the label, then either a short [value]
 * (what the choice leads to) or a chevron. Pass a [color] such as Danger for a destructive
 * choice; the icon takes the same color and the chevron is left off.
 */
@Composable
internal fun SheetActionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    value: String? = null,
    color: Color = TextPrimary,
) {
    val plain = color == TextPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (plain) TextMuted else color, modifier = Modifier.size(18.dp))
        Text(
            text = label,
            fontFamily = SansFamily,
            fontSize = 15.sp,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        when {
            value != null -> Text(text = value, fontFamily = SansFamily, fontSize = 13.sp, color = TextDim, maxLines = 1)
            plain -> Icon(IconChevronRight, contentDescription = null, tint = TextDim, modifier = Modifier.size(16.dp))
        }
    }
}
