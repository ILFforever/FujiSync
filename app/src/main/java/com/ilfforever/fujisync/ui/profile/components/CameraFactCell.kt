package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** One label-over-value cell in a camera card's facts strip. Cells after the first get a hairline. */
@Composable
internal fun RowScope.CameraFactCell(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    first: Boolean = false,
) {
    Row(modifier = Modifier.weight(1f).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
        if (!first) Box(modifier = Modifier.width(1.dp).fillMaxHeight().padding(vertical = 10.dp).background(Border))
        Column(
            modifier = Modifier.padding(start = if (first) 16.dp else 12.dp, end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = label, fontFamily = SansFamily, fontSize = 11.sp, color = TextMuted)
            Text(text = value, fontFamily = SansFamily, fontSize = 13.sp, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** A USB ID shortened to its last four characters, the part people tell cameras apart by. */
internal fun shortSerial(serial: String): String =
    if (serial.length > 6) "…" + serial.takeLast(4) else serial.ifBlank { "Unknown" }
