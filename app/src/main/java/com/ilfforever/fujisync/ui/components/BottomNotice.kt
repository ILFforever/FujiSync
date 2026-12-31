package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * A short message at the bottom of the screen, for results that have no button to grow out of.
 * With [onClose] it has a close button and is meant to stay until the user presses it.
 */
@Composable
internal fun BottomNotice(
    text: String,
    ok: Boolean,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier = modifier
            .widthIn(max = 480.dp)
            .heightIn(min = 52.dp)
            .background(PanelHigh, shape)
            .border(1.dp, BorderStrong, shape)
            .padding(start = 12.dp, end = if (onClose != null) 6.dp else 20.dp, top = 10.dp, bottom = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusMark(ok = ok, size = 28.dp)
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (onClose != null) {
            IconButton(onClick = onClose, modifier = Modifier.padding(start = 4.dp).size(40.dp)) {
                Icon(IconClose, contentDescription = "Close", tint = TextMuted, modifier = Modifier.size(16.dp))
            }
        }
    }
}
