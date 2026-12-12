package com.ilfforever.fujisync.ui.camera.components

import com.ilfforever.fujisync.ui.theme.ThemeState
import com.ilfforever.fujisync.ui.theme.PanelLow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawWithContent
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

/**
 * The camera photo behind the welcome title. On dark themes it is a dim greyscale ghost; on
 * Light it is shown close to full strength, with its left edge faded into the panel so it
 * never fights the title text.
 */
@Composable
internal fun WelcomeCameraShade(drawable: Int?, width: Dp, modifier: Modifier = Modifier) {
    val light = ThemeState.palette.isLight
    val panel = PanelLow
    Image(
        painter = painterResource(drawable ?: R.drawable.camera_xh2),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        colorFilter = if (light) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
        alpha = if (light) 0.95f else 0.38f,
        modifier = modifier
            .width(width)
            .then(
                if (light) {
                    Modifier.drawWithContent {
                        drawContent()
                        drawRect(Brush.horizontalGradient(listOf(panel, panel.copy(alpha = 0f)), endX = size.width * 0.5f))
                    }
                } else {
                    Modifier
                },
            ),
    )
}
