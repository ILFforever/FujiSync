package com.ilfforever.fujisync.ui.detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconClose
import com.ilfforever.fujisync.ui.components.IconCopy
import com.ilfforever.fujisync.ui.components.IconEdit
import com.ilfforever.fujisync.ui.components.IconMore
import com.ilfforever.fujisync.ui.components.IconQrCode
import com.ilfforever.fujisync.ui.components.IconStar
import com.ilfforever.fujisync.ui.components.IconStarFilled
import com.ilfforever.fujisync.ui.components.IconTrash
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val DeleteRed = Color(0xFFE05252)

/** Close on the left; star, edit and the More menu on the right. */
@Composable
internal fun RecipeDetailHeader(
    favorite: Boolean,
    interactionsEnabled: Boolean,
    onClose: () -> Unit,
    /** Off in a tablet's detail pane, where the list beside it is the way out. */
    showClose: Boolean = true,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onClone: () -> Unit,
    onShowQr: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showClose) {
            IconButton(onClick = onClose, enabled = interactionsEnabled, modifier = Modifier.size(40.dp)) {
                Icon(IconClose, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
        } else {
            Spacer(Modifier.size(40.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            var moreExpanded by remember { mutableStateOf(false) }
            LaunchedEffect(interactionsEnabled) {
                if (!interactionsEnabled) moreExpanded = false
            }
            IconButton(onClick = onToggleFavorite, enabled = interactionsEnabled, modifier = Modifier.size(40.dp)) {
                Icon(
                    if (favorite) IconStarFilled else IconStar,
                    contentDescription = if (favorite) "Remove favorite" else "Add favorite",
                    tint = if (favorite) Gold else TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onEdit, enabled = interactionsEnabled, modifier = Modifier.size(40.dp)) {
                Icon(IconEdit, contentDescription = "Edit", tint = TextMuted, modifier = Modifier.size(18.dp))
            }
            Box {
                IconButton(onClick = { moreExpanded = true }, enabled = interactionsEnabled, modifier = Modifier.size(40.dp)) {
                    Icon(IconMore, contentDescription = "More", tint = TextMuted, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(
                    expanded = interactionsEnabled && moreExpanded,
                    onDismissRequest = { moreExpanded = false },
                    offset = DpOffset(x = 0.dp, y = 4.dp),
                    containerColor = PanelHigh,
                    tonalElevation = 0.dp,
                    shadowElevation = 12.dp,
                    border = BorderStroke(1.dp, Border),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    DetailMenuItem("Clone", IconCopy, enabled = interactionsEnabled) { moreExpanded = false; onClone() }
                    DetailMenuItem("QR code", IconQrCode, enabled = interactionsEnabled) { moreExpanded = false; onShowQr() }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Border))
                    DetailMenuItem("Delete", IconTrash, enabled = interactionsEnabled, tint = DeleteRed, labelColor = DeleteRed) {
                        moreExpanded = false
                        onDelete()
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailMenuItem(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    tint: Color = TextDim,
    labelColor: Color = TextPrimary,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Text(label, fontFamily = SansFamily, fontSize = 13.sp, color = labelColor)
    }
}
