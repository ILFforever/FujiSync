package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.Appear
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.eased
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.hop
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.span
import com.ilfforever.fujisync.ui.theme.Gold

/** Tab strip down the left of the SET UP page; index 5 is the set-up (wrench) tab. */
private const val TAB_COUNT = 7
private const val SETUP_TAB = 5

/**
 * The X-H2 menu on the rear screen, simplified: SET UP with the cursor stepping down to
 * CONNECTION SETTING, a press, a cut to SELECT CONNECTION SETTING, the cursor stepping to
 * 5: USB RAW CONV./BACKUP RESTORE, and a press that sets it (gold tick). White on black like the
 * camera; gold only where the camera would use its accent colour. Laid out in close-up units
 * (screen px at the push-in) and scaled onto the screen, so the words are crisp when it matters.
 */
internal fun DrawScope.drawCameraMenu(g: ConnectStageGeometry, p: ConnectStagePaints, text: ConnectStageText, t: Float, alpha: Float) {
    if (alpha <= 0f) return
    val lcd = g.lcd
    val z = g.lcdZoom
    val w = lcd.width * z
    val h = lcd.height * z
    // The camera cuts between pages; a short blank on each side keeps the two from ever
    // showing at once.
    val switch = ConnectTimeline.PAGE1_PRESS + 140f
    val out = 1f - span(t, switch - 50f, switch)
    val enter = span(t, switch, switch + 70f)
    clipRect(lcd.left, lcd.top, lcd.right, lcd.bottom) {
        translate(lcd.left, lcd.top) {
            scale(1f / z, 1f / z, pivot = Offset.Zero) {
                if (t < switch) drawSetUpPage(g, p, text, t, w, h, alpha * out)
                else drawConnectionPage(g, text, t, w, h, alpha * enter)
            }
        }
    }
}

private fun DrawScope.drawSetUpPage(g: ConnectStageGeometry, p: ConnectStagePaints, text: ConnectStageText, t: Float, w: Float, h: Float, a: Float) {
    val strip = g.px(30f)
    val header = g.px(22f)
    val footer = g.px(17f)
    val rowH = (h - header - footer) / ConnectTimeline.PAGE1_ROWS
    val pad = g.px(8f)

    // Tab strip.
    drawRect(Color(0xFF121110).copy(alpha = a), Offset.Zero, Size(strip, h))
    val tabH = (h - g.px(8f)) / TAB_COUNT
    for (i in 0 until TAB_COUNT) {
        val cy = g.px(4f) + tabH * i + tabH / 2
        val selected = i == SETUP_TAB
        if (selected) drawRect(LcdBar.copy(alpha = a), Offset(0f, cy - tabH / 2), Size(strip, tabH))
        drawTabGlyph(g, p, text, i, strip / 2 - g.px(3f), cy, if (selected) LcdInk else LcdDim, a)
        if (selected) drawRect(Gold.copy(alpha = a), Offset(strip - g.px(7f), cy - g.px(2.5f)), Size(g.px(5f), g.px(5f)))
    }

    // Header: wrench glyph and SET UP, a rule under it.
    val x0 = strip + pad
    drawWrench(g, p, x0 + g.px(5f), header / 2, LcdInk.copy(alpha = a))
    drawLabel(text.setUpTitle, x0 + g.px(14f), header / 2, LcdInk, a)
    drawLine(LcdRule.copy(alpha = a), Offset(strip, header), Offset(w, header), g.px(1f))

    val cursor = hop(t, ConnectTimeline.PAGE1_MOVE_START, ConnectTimeline.PAGE1_MOVE_END, ConnectTimeline.PAGE1_TARGET)
    val pressed = pressFlash(t, ConnectTimeline.PAGE1_PRESS)
    drawCursor(g, strip + g.px(2f), header + cursor * rowH, w - strip - g.px(4f), rowH, pressed, 0f, a)
    for (row in text.setUpRows.indices) {
        drawLabel(text.setUpRows[row], x0, header + row * rowH + rowH / 2, LcdInk, a)
    }
    // Arrow on the cursor row, as on the camera.
    val ay = header + cursor * rowH + rowH / 2
    val ax = w - g.px(10f)
    drawLine(LcdInk.copy(alpha = a), Offset(ax - g.px(2.5f), ay - g.px(3f)), Offset(ax + g.px(0.5f), ay), g.px(1.3f))
    drawLine(LcdInk.copy(alpha = a), Offset(ax - g.px(2.5f), ay + g.px(3f)), Offset(ax + g.px(0.5f), ay), g.px(1.3f))

    // Footer: BACK in a small key, then EXIT.
    val fy = h - footer / 2
    val exitX = w - pad - text.exit.size.width
    val keyW = text.back.size.width + g.px(6f)
    val keyX = exitX - g.px(4f) - keyW
    drawRoundRect(LcdDim.copy(alpha = a), Offset(keyX, fy - g.px(5.5f)), Size(keyW, g.px(11f)), CornerRadius(g.px(2f)))
    drawLabel(text.back, keyX + g.px(3f), fy, Color.Black, a)
    drawLabel(text.exit, exitX, fy, LcdInk, a)
}

private fun DrawScope.drawConnectionPage(g: ConnectStageGeometry, text: ConnectStageText, t: Float, w: Float, h: Float, a: Float) {
    val header = g.px(22f)
    val rowH = (h - header - g.px(5f)) / ConnectTimeline.PAGE2_ROWS
    val pad = g.px(8f)

    drawLabel(text.connectionTitle, pad, header / 2, LcdInk, a)
    drawLabel(text.pageCount, w - pad - text.pageCount.size.width, header / 2, LcdInk, a)
    drawLine(LcdRule.copy(alpha = a), Offset(0f, header), Offset(w, header), g.px(1f))

    val cursor = hop(t, ConnectTimeline.PAGE2_MOVE_START, ConnectTimeline.PAGE2_MOVE_END, ConnectTimeline.PAGE2_TARGET)
    val set = eased(t, ConnectTimeline.PAGE2_PRESS, ConnectTimeline.CHECK_END, Appear)
    val pressed = pressFlash(t, ConnectTimeline.PAGE2_PRESS)
    drawCursor(g, g.px(2f), header + cursor * rowH, w - g.px(4f), rowH, pressed, set, a)

    val numberX = pad + g.px(4f)
    val iconX = numberX + g.px(16f)
    val labelX = iconX + g.px(19f)
    for (row in text.connectionRows.indices) {
        val cy = header + row * rowH + rowH / 2
        val empty = row >= FIRST_EMPTY_CONNECTION_ROW
        val ink = if (empty) LcdDim else LcdInk
        drawLabel(text.numbers[row], numberX, cy, ink, a)
        if (!empty) {
            // The camera's little mode icons, reduced to a cable mark and a mode tile.
            drawRect(LcdInk.copy(alpha = 0.85f * a), Offset(iconX, cy - g.px(2.5f)), Size(g.px(6f), g.px(5f)))
            drawRect(LcdInk.copy(alpha = 0.85f * a), Offset(iconX + g.px(7.5f), cy - g.px(3.5f)), Size(g.px(8f), g.px(7f)))
            drawRect(Color.Black.copy(alpha = a), Offset(iconX + g.px(8.8f), cy - g.px(2.2f)), Size(g.px(5.4f), g.px(4.4f)))
        }
        drawLabel(text.connectionRows[row], if (empty) iconX + g.px(4f) else labelX, cy, ink, a)
    }

    if (set > 0f) {
        // Set: a gold tick at the end of the chosen row.
        val cy = header + ConnectTimeline.PAGE2_TARGET * rowH + rowH / 2
        val x = w - g.px(14f)
        val c = Gold.copy(alpha = a)
        val s = set
        drawLine(c, Offset(x - g.px(3.5f), cy), Offset(x - g.px(3.5f) + g.px(2.5f) * s, cy + g.px(2.5f) * s), g.px(1.6f))
        if (s > 0.5f) {
            val q = (s - 0.5f) * 2f
            drawLine(c, Offset(x - g.px(1f), cy + g.px(2.5f)), Offset(x - g.px(1f) + g.px(5f) * q, cy + g.px(2.5f) - g.px(6f) * q), g.px(1.6f))
        }
    }
}

/** The grey cursor bar with a gold edge; brightens on a press, warms to gold once set. */
private fun DrawScope.drawCursor(g: ConnectStageGeometry, x: Float, y: Float, w: Float, h: Float, pressed: Float, set: Float, a: Float) {
    val bar = lerp(lerp(LcdBar, LcdBarPressed, pressed), Gold.copy(alpha = 0.30f), set)
    drawRect(bar.copy(alpha = bar.alpha * a), Offset(x, y + g.px(1f)), Size(w, h - g.px(2f)))
    drawRect(Gold.copy(alpha = a), Offset(x, y + g.px(1f)), Size(g.px(3f), h - g.px(2f)))
}

/** 0..1 for 140 ms after a press, then back: the row lighting as the button goes down. */
private fun pressFlash(t: Float, press: Float): Float {
    val d = t - press
    if (d < 0f || d > 220f) return 0f
    return if (d < 60f) d / 60f else 1f - (d - 60f) / 160f
}

private fun DrawScope.drawLabel(label: TextLayoutResult, x: Float, cy: Float, color: Color, a: Float) {
    drawText(label, color = color, topLeft = Offset(x, cy - label.size.height / 2f), alpha = a)
}

private fun DrawScope.drawTabGlyph(g: ConnectStageGeometry, p: ConnectStagePaints, text: ConnectStageText, i: Int, x: Float, cy: Float, ink: Color, a: Float) {
    val c = ink.copy(alpha = a)
    when (i) {
        0 -> drawLabel(text.tabIq, x - g.px(2f), cy, ink, a)
        1 -> drawLabel(text.tabAf, x - g.px(1f), cy, ink, a)
        2 -> { // still camera
            drawRect(c, Offset(x - g.px(1f), cy - g.px(3f)), Size(g.px(10f), g.px(7f)))
            drawCircle(Color.Black.copy(alpha = a), g.px(2f), Offset(x + g.px(4f), cy + g.px(0.5f)))
        }
        3 -> { // flash
            drawLine(c, Offset(x + g.px(5f), cy - g.px(5f)), Offset(x + g.px(1.5f), cy + g.px(0.5f)), g.px(1.5f))
            drawLine(c, Offset(x + g.px(1.5f), cy + g.px(0.5f)), Offset(x + g.px(6f), cy - g.px(0.5f)), g.px(1.5f))
            drawLine(c, Offset(x + g.px(6f), cy - g.px(0.5f)), Offset(x + g.px(2.5f), cy + g.px(5f)), g.px(1.5f))
        }
        4 -> { // movie
            drawRect(c, Offset(x - g.px(1f), cy - g.px(3f)), Size(g.px(7f), g.px(6f)))
            drawLine(c, Offset(x + g.px(6f), cy), Offset(x + g.px(9f), cy - g.px(2.5f)), g.px(1.4f))
            drawLine(c, Offset(x + g.px(6f), cy), Offset(x + g.px(9f), cy + g.px(2.5f)), g.px(1.4f))
        }
        5 -> drawWrench(g, p, x + g.px(4f), cy, c)
        else -> drawLabel(text.tabMy, x - g.px(1.5f), cy, ink, a)
    }
}

/** A small wrench: a diagonal handle with a ring head. */
private fun DrawScope.drawWrench(g: ConnectStageGeometry, p: ConnectStagePaints, cx: Float, cy: Float, c: Color) {
    drawLine(c, Offset(cx - g.px(4f), cy + g.px(4f)), Offset(cx + g.px(1f), cy - g.px(1f)), g.px(2f))
    drawCircle(c, g.px(2.6f), Offset(cx + g.px(2.2f), cy - g.px(2.2f)), style = p.ring)
}
