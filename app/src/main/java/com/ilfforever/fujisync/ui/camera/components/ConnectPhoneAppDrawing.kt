package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.drawText
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.Appear
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.eased
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.span
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private const val SLOTS = 7

/**
 * FujiSync on the phone, in the user's theme: header with a connection dot, the C1–C7 slot
 * board, and the gold Scan USB Camera button. The button takes a quick press (it dips, a soft
 * ripple, then waits dimmed while Android asks); once access is allowed it becomes a progress
 * bar while the slots fill one by one, then returns to gold.
 */
internal fun DrawScope.drawAppScreen(g: ConnectStageGeometry, text: ConnectStageText, t: Float, wake: Float) {
    val s = g.screen
    val pad = g.px(4.5f)
    val linked = eased(t, ConnectTimeline.PROMPT_OUT_END, ConnectTimeline.APP_IN_END, Appear)
    val read = span(t, ConnectTimeline.APP_IN_END, ConnectTimeline.READ_END)

    // Status bar.
    val sy = s.top + g.px(5f)
    drawRoundRect(TextMuted.copy(alpha = wake), Offset(s.left + pad, sy - g.px(0.8f)), Size(g.px(7f), g.px(1.6f)), CornerRadius(g.px(0.8f)))
    drawRoundRect(TextMuted.copy(alpha = wake), Offset(s.right - pad - g.px(8f), sy - g.px(0.8f)), Size(g.px(8f), g.px(1.6f)), CornerRadius(g.px(0.8f)))

    // Header: wordmark bar and the connection dot, which turns gold when access is allowed.
    val hy = s.top + g.px(14f)
    drawRoundRect(TextPrimary.copy(alpha = 0.85f * wake), Offset(s.left + pad, hy - g.px(1.2f)), Size(s.width * 0.38f, g.px(2.4f)), CornerRadius(g.px(1f)))
    drawCircle(lerp(TextDim, Gold, linked).copy(alpha = wake), g.px(1.8f), Offset(s.right - pad - g.px(2f), hy))

    // Slot board, C1 to C7: empty until read, then each fills in turn.
    val gridTop = hy + g.px(7f)
    val gap = g.px(2.5f)
    val tileW = (s.width - pad * 2 - gap) / 2
    val tileH = g.px(12f)
    for (i in 0 until SLOTS) {
        val filled = Appear.transform(((read * SLOTS) - i).coerceIn(0f, 1f))
        val o = Offset(s.left + pad + (i % 2) * (tileW + gap), gridTop + (i / 2) * (tileH + gap))
        drawRoundRect(lerp(PanelLow, PanelHigh, filled).copy(alpha = wake), o, Size(tileW, tileH), CornerRadius(g.px(2.5f)))
        drawRoundRect(lerp(TextDim, TextMuted, filled).copy(alpha = wake), Offset(o.x + g.px(2.5f), o.y + g.px(2.5f)), Size(g.px(4f), g.px(1.6f)), CornerRadius(g.px(0.8f)))
        if (filled > 0f) {
            drawRoundRect(TextPrimary.copy(alpha = 0.8f * filled * wake), Offset(o.x + g.px(2.5f), o.y + tileH - g.px(4.5f)), Size((tileW - g.px(6f)) * filled, g.px(1.8f)), CornerRadius(g.px(0.9f)))
        }
    }

    drawScanButton(g, text, t, wake, linked, read)
}

private fun DrawScope.drawScanButton(g: ConnectStageGeometry, text: ConnectStageText, t: Float, wake: Float, linked: Float, read: Float) {
    val bar = g.scanBar
    val radius = CornerRadius(bar.height / 2)
    // Press: a quick dip in, back out.
    val down = span(t, ConnectTimeline.SCAN_TAP - 40f, ConnectTimeline.SCAN_TAP) - span(t, ConnectTimeline.SCAN_UP, ConnectTimeline.SCAN_UP + 90f)
    // Waiting for Android: the button dims until access is allowed.
    val waiting = span(t, ConnectTimeline.SCAN_UP, ConnectTimeline.SCAN_UP + 120f) * (1f - linked)
    // Reading: gold runs along the bar as the slots fill; full gold again when done.
    val reading = if (linked > 0f && read < 1f) 1f else 0f

    val press = 1f - 0.035f * down
    scale(press, press, pivot = bar.center) {
        if (reading > 0f) {
            drawRoundRect(PanelHigh.copy(alpha = wake), bar.topLeft, bar.size, radius)
            clipRect(bar.left, bar.top, bar.left + bar.width * read, bar.bottom) {
                drawRoundRect(Gold.copy(alpha = wake), bar.topLeft, bar.size, radius)
            }
        } else {
            drawRoundRect(Gold.copy(alpha = wake * (1f - 0.4f * waiting)), bar.topLeft, bar.size, radius)
        }

        // Soft ripple from the touch, inside the button.
        val ripple = span(t, ConnectTimeline.SCAN_TAP - 20f, ConnectTimeline.SCAN_TAP + 380f)
        if (ripple > 0f && ripple < 1f) {
            clipRect(bar.left, bar.top, bar.right, bar.bottom) {
                drawCircle(Bg.copy(alpha = 0.22f * (1f - ripple) * wake), bar.width * 0.55f * Appear.transform(ripple), bar.center)
            }
        }

        // Label, laid out for the close-up on the button.
        val label = text.scanLabel
        val z = g.appZoom
        val labelAlpha = wake * (1f - 0.45f * waiting) * (1f - reading)
        if (labelAlpha > 0f) {
            scale(1f / z, 1f / z, pivot = bar.center) {
                drawText(
                    label,
                    color = Bg,
                    topLeft = Offset(bar.center.x - label.size.width / 2f, bar.center.y - label.size.height / 2f),
                    alpha = labelAlpha,
                )
            }
        }
    }
}
