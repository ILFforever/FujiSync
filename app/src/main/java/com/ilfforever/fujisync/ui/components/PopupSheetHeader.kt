package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The top of a popup: a small uppercase label, an optional big title and one muted line, and a
 * close button on the right. Used by [PopupSheet] and by panels laid over the live picture.
 */
@Composable
internal fun PopupSheetHeader(
    label: String,
    title: String?,
    line: String?,
    onClose: () -> Unit,
    closeEnabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            SectionLabel(text = label)
            if (title != null) {
                Text(
                    text = title,
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            if (line != null) {
                Text(
                    text = line,
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .offset(x = 8.dp, y = (-6).dp)
                .size(40.dp)
                .clip(CircleShape)
                .clickable(enabled = closeEnabled, onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                IconClose,
                contentDescription = "Close",
                tint = if (closeEnabled) TextMuted else TextMuted.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
