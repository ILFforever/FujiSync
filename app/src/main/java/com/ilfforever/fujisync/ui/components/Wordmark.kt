package com.ilfforever.fujisync.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The app's wordmark: FUJI in bold, SYNC in regular, then a gold full stop. No icon.
 * The nav rail is only 96dp wide, so [compact] shows just F and the full stop.
 */
@Composable
fun Wordmark(compact: Boolean = false) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(if (compact) "F" else "FUJI") }
            if (!compact) append("SYNC")
            withStyle(SpanStyle(color = Gold)) { append(".") }
        },
        fontFamily = MonoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = if (compact) 18.sp else 15.sp,
        letterSpacing = if (compact) 0.sp else 1.6.sp,
        color = TextPrimary,
    )
}
