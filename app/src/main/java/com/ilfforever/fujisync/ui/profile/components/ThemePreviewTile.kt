package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.model.ThemeMode
import com.ilfforever.fujisync.ui.theme.AmoledPalette
import com.ilfforever.fujisync.ui.theme.DarkPalette
import com.ilfforever.fujisync.ui.theme.FujiPalette
import com.ilfforever.fujisync.ui.theme.LightPalette

/**
 * A tiny picture of the app in one theme: header, a heading, two recipe cards and a tab bar.
 * Auto shows Light with Dark cut in along a diagonal. It always draws from its own palette,
 * so a tile looks the same whatever theme the app is in right now.
 */
@Composable
internal fun ThemePreviewTile(mode: ThemeMode, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        when (mode) {
            ThemeMode.Light -> drawMiniApp(LightPalette)
            ThemeMode.Dark -> drawMiniApp(DarkPalette)
            ThemeMode.Amoled -> drawMiniApp(AmoledPalette)
            ThemeMode.Auto -> {
                drawMiniApp(LightPalette)
                val darkHalf = Path().apply {
                    moveTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                clipPath(darkHalf) { drawMiniApp(DarkPalette) }
            }
        }
    }
}

private fun DrawScope.drawMiniApp(p: FujiPalette) {
    val w = size.width
    val h = size.height
    fun bar(x: Float, y: Float, width: Float, height: Float, color: androidx.compose.ui.graphics.Color, radius: Float = height / 2f) =
        drawRoundRect(color, Offset(x * w, y * h), Size(width * w, height * h), CornerRadius(radius * h))

    drawRect(p.bg)

    // Header: logo square and a short title.
    drawRoundRect(p.gold, Offset(0.10f * w, 0.08f * h), Size(0.09f * w, 0.09f * w), CornerRadius(0.02f * w))
    bar(0.23f, 0.105f, 0.30f, 0.035f, p.textPrimary.copy(alpha = 0.8f))

    // Heading.
    bar(0.10f, 0.22f, 0.48f, 0.055f, p.textPrimary)

    // Two recipe cards.
    listOf(0.33f, 0.575f).forEach { top ->
        val cardTop = top * h
        val cardHeight = 0.21f * h
        val left = 0.10f * w
        val cardWidth = 0.80f * w
        drawRoundRect(p.panelLow, Offset(left, cardTop), Size(cardWidth, cardHeight), CornerRadius(0.04f * w))
        drawRoundRect(p.borderStrong, Offset(left, cardTop), Size(cardWidth, cardHeight), CornerRadius(0.04f * w), style = Stroke(1.dp.toPx() * 0.6f))
        bar(0.16f, top + 0.04f, 0.22f, 0.022f, p.textMuted)
        bar(0.16f, top + 0.095f, 0.42f, 0.04f, p.textPrimary.copy(alpha = 0.9f))
        drawCircle(p.gold, radius = 0.022f * w, center = Offset(0.82f * w, cardTop + 0.05f * h))
    }

    // Tab bar.
    drawRect(p.panelLow, Offset(0f, 0.86f * h), Size(w, 0.14f * h))
    for (i in 0 until 4) {
        drawCircle(
            color = if (i == 0) p.gold else p.textDim,
            radius = 0.022f * w,
            center = Offset((0.17f + i * 0.22f) * w, 0.93f * h),
        )
    }
}
