package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** The app's wordmark at About's size: FUJI in bold, SYNC in regular and a gold full stop. */
@Composable
internal fun AboutWordmark(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("FUJI") }
                append("SYNC")
                withStyle(SpanStyle(color = Gold)) { append(".") }
            },
            fontFamily = MonoFamily,
            fontSize = 20.sp,
            letterSpacing = 2.4.sp,
            color = TextPrimary,
        )
    }
}
