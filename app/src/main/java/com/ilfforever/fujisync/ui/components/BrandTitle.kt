package com.ilfforever.fujisync.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * "FujiSync." in the large title size, with the gold full stop. The welcome card, the terms
 * page and the splash all draw it from here so the splash can land on it exactly.
 * [dotAlpha] fades the gold full stop in on its own; it changes colour only, never the layout.
 */
@Composable
fun BrandTitle(modifier: Modifier = Modifier, dotAlpha: Float = 1f) {
    Text(
        text = buildAnnotatedString {
            append("FujiSync")
            withStyle(SpanStyle(color = Gold.copy(alpha = dotAlpha))) { append(".") }
        },
        fontFamily = SansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-0.8).sp,
        color = TextPrimary,
        maxLines = 1,
        softWrap = false,
        modifier = modifier,
    )
}
