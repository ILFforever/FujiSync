package com.ilfforever.fujisync.ui.transfer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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

/** A panel of [TransferListRow]s for the smaller ways in and out. */
@Composable
internal fun TransferListPanel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow),
        content = content,
    )
}

/** One 54dp row in a [TransferListPanel]. Disabled rows dim and stop taking taps. */
@Composable
internal fun TransferListRow(
    icon: ImageVector,
    title: String,
    hint: String,
    onClick: () -> Unit,
    showDivider: Boolean = false,
    enabled: Boolean = true,
) {
    if (showDivider) Spacer(Modifier.fillMaxWidth().height(1.dp).background(Border))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(start = 16.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) Gold else TextDim, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                color = if (enabled) TextPrimary else TextDim,
            )
            Text(text = hint, fontFamily = SansFamily, fontSize = 12.sp, lineHeight = 16.sp, color = TextDim)
        }
        Icon(IconChevronRight, contentDescription = null, tint = TextDim, modifier = Modifier.size(14.dp))
    }
}
