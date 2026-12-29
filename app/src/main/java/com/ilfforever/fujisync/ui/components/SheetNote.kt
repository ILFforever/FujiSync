package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/** A short muted line of help inside a popup, set in from the sheet's edge like the header. */
@Composable
internal fun SheetNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextMuted,
        modifier = modifier.padding(horizontal = 4.dp),
    )
}
