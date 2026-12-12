package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.R
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** "Welcome to FujiSync." with the gold full stop, shared by both welcome layouts. */
@Composable
internal fun WelcomeTitle(body: String, modifier: Modifier = Modifier, bodyWidth: Dp? = null) {
    Column(modifier = modifier) {
        SectionLabel(text = "Welcome to")
        Text(
            text = buildAnnotatedString {
                append("FujiSync")
                withStyle(SpanStyle(color = Gold)) { append(".") }
            },
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 44.sp,
            lineHeight = 50.sp,
            letterSpacing = (-0.8).sp,
            color = TextPrimary,
        )
        Text(
            text = body,
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = TextMuted,
            modifier = Modifier
                .padding(top = 8.dp)
                .then(if (bodyWidth != null) Modifier.width(bodyWidth) else Modifier),
        )
    }
}

/** A dimmed, greyscale camera photo that sits behind the welcome title. */
@Composable
internal fun WelcomeCameraShade(drawable: Int?, width: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(drawable ?: R.drawable.camera_xh2),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
        alpha = 0.38f,
        modifier = modifier.width(width),
    )
}
