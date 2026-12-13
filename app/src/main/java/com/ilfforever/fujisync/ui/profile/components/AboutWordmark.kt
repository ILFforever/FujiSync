package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** The app's wordmark at About's size: the gold mark, then FUJI in bold and SYNC in regular. */
@Composable
internal fun AboutWordmark(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(22.dp)) {
            Box(Modifier.matchParentSize().clip(RoundedCornerShape(3.dp)).background(Gold))
            Box(Modifier.matchParentSize().padding(5.dp).clip(RoundedCornerShape(1.dp)).background(Bg))
            Box(Modifier.matchParentSize().padding(8.dp).background(Gold))
        }
        Spacer(Modifier.width(14.dp))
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
