package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconFolder
import com.ilfforever.fujisync.ui.components.IconTrash
import com.ilfforever.fujisync.ui.theme.Danger
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val BarShape = RoundedCornerShape(16.dp)

/**
 * Actions for picked recipes, shown only after a long press. Compose a set leads,
 * since arranging picks into C1 to C7 is the reason most people select at all.
 */
@Composable
internal fun LibrarySelectionBar(
    onComposeSet: () -> Unit,
    onAddToGroup: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            // The tab bar below already clears the system navigation bar, so no extra inset here.
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp)
            // Lifted off the cards: a real shadow, a lighter tone and a firmer edge.
            .shadow(20.dp, BarShape, ambientColor = Color.Black.copy(alpha = 0.5f), spotColor = Color.Black.copy(alpha = 0.5f))
            .clip(BarShape)
            .background(PanelHigh)
            .border(1.dp, BorderStrong, BarShape)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Gold)
                .clickable(onClick = onComposeSet),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "COMPOSE A SET",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                color = Bg,
            )
        }
        SelectionIconButton(icon = IconFolder, label = "Move to folder", tint = TextPrimary, onClick = onAddToGroup)
        SelectionIconButton(
            icon = IconTrash,
            label = "Delete",
            tint = Danger,
            container = Danger.copy(alpha = 0.14f),
            onClick = onDelete,
        )
    }
}

@Composable
private fun SelectionIconButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    container: Color = PanelLow,
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(container)
            .clickable(onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp))
    }
}
