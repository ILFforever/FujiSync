package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * A read-only fact in a [SheetPanel]: a small gold line icon, the label on the left and the
 * value on the right. [monospace] suits ids such as a USB ID.
 */
@Composable
internal fun SheetStatRow(
    label: String,
    value: String,
    icon: ImageVector? = null,
    monospace: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(17.dp))
        }
        Text(text = label, fontFamily = SansFamily, fontSize = 14.sp, color = TextMuted, modifier = Modifier.weight(1f))
        Text(
            text = value,
            fontFamily = if (monospace) MonoFamily else SansFamily,
            fontSize = if (monospace) 13.sp else 15.sp,
            letterSpacing = if (monospace) 0.4.sp else 0.sp,
            color = TextPrimary,
            maxLines = 1,
        )
    }
}
