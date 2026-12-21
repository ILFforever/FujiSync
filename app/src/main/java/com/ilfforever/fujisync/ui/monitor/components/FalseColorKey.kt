package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/** What each false color means, written in that color. Matches ExposureAids' bands. */
private val Bands = listOf(
    Color(0xFFFF3B30) to "Red clipped",
    Color(0xFFFFD60A) to "Yellow near clipping",
    Color(0xFFFF7AB6) to "Pink skin",
    Color(0xFF34C759) to "Green middle gray",
    Color(0xFF2F6BFF) to "Blue near black",
    Color(0xFF7B3FC4) to "Purple crushed",
)

/** The same colours read by stops from middle gray, for false color on log footage. Matches LogFalseColor. */
private val LogBands = listOf(
    Color(0xFFFF3B30) to "Red clipping",
    Color(0xFFFFD60A) to "Yellow within a stop of clipping",
    Color(0xFFFF7AB6) to "Pink one stop over",
    Color(0xFF34C759) to "Green middle gray",
    Color(0xFF2F6BFF) to "Blue 3.5 to 5 stops under",
    Color(0xFF7B3FC4) to "Purple more than 5 under",
)

@Composable
internal fun FalseColorKey(modifier: Modifier = Modifier, log: Boolean = false) {
    val text = buildAnnotatedString {
        (if (log) LogBands else Bands).forEachIndexed { i, (color, words) ->
            if (i > 0) append("   ")
            withStyle(SpanStyle(color = color)) { append(words) }
        }
    }
    Text(text = text, fontFamily = SansFamily, fontSize = 13.sp, lineHeight = 20.sp, color = TextMuted, modifier = modifier)
}
