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
import androidx.compose.ui.text.drawText
import androidx.compose.ui.util.lerp
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.Appear
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.CameraMove
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.eased
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.span
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The phone, upright: black glass in a metal frame, side keys, punch-hole camera. Dark until
 * step 3, when it wakes on FujiSync (themed, so it matches the user's own app; see
 * drawAppScreen). A fingertip taps Scan USB Camera, quickly and quietly; the Android USB prompt
 * snaps up over a dimmed screen and waits; the fingertip comes back and taps OK.
 */
internal fun DrawScope.drawPhone(g: ConnectStageGeometry, p: ConnectStagePaints, text: ConnectStageText, t: Float) {
    val phone = g.phone
    val screen = g.screen

    drawSoftShadow(g, p, phone.left + g.px(4f), phone.right - g.px(4f), phone.bottom)
    // Side keys on the right edge: volume rocker and power.
    drawRoundRect(BodyMid, Offset(phone.right - g.px(1f), phone.top + phone.height * 0.20f), Size(g.px(2.2f), phone.height * 0.16f), CornerRadius(g.px(1f)))
    drawRoundRect(BodyMid, Offset(phone.right - g.px(1f), phone.top + phone.height * 0.42f), Size(g.px(2.2f), phone.height * 0.08f), CornerRadius(g.px(1f)))

    val outer = CornerRadius(g.px(9f))
    drawRoundRect(p.phoneFrame, phone.topLeft, phone.size, outer)
    drawRoundRect(Glass, Offset(phone.left + g.px(1f), phone.top + g.px(1f)), Size(phone.width - g.px(2f), phone.height - g.px(2f)), CornerRadius(g.px(8f)))

    val wake = eased(t, ConnectTimeline.PHONE_WAKE_START, ConnectTimeline.PHONE_WAKE_END, Appear)
    val inner = CornerRadius(g.px(7f))
    if (wake > 0f) {
        drawRoundRect(Bg.copy(alpha = wake), screen.topLeft, screen.size, inner)
        clipRect(screen.left, screen.top, screen.right, screen.bottom) {
            drawAppScreen(g, text, t, wake)
            drawPrompt(g, p, text, t)
        }
    }
    drawCircle(Glass, g.px(1.7f), Offset(screen.center.x, screen.top + g.px(5f)))
    drawCircle(p.rim, g.px(1.7f), Offset(screen.center.x, screen.top + g.px(5f)), style = p.fine)
    drawRoundRect(p.phoneSheen, screen.topLeft, screen.size, inner)
    // Port on the bottom edge.
    drawRoundRect(Glass, Offset(g.phonePort.x - g.px(4.5f), g.phonePort.y - g.px(1.2f)), Size(g.px(9f), g.px(2f)), CornerRadius(g.px(1f)))
    drawTouch(g, p, t)
}

/**
 * The Android USB prompt. It appears quickly (180 ms, no bounce, as Android does), then simply
 * waits. Laid out in close-up units so its words are crisp at the push-in.
 */
private fun DrawScope.drawPrompt(g: ConnectStageGeometry, p: ConnectStagePaints, text: ConnectStageText, t: Float) {
    val appear = eased(t, ConnectTimeline.PROMPT_IN_START, ConnectTimeline.PROMPT_IN_END, Appear)
    val leave = eased(t, ConnectTimeline.PROMPT_OUT_START, ConnectTimeline.PROMPT_OUT_END, Appear)
    val a = appear * (1f - leave)
    if (a <= 0f) return
    val s = g.screen
    drawRect(Color.Black.copy(alpha = 0.45f * a), s.topLeft, s.size)

    val card = g.promptCard
    val z = g.promptZoom
    val grow = lerp(0.94f, 1f, appear) * lerp(1f, 0.97f, leave)
    scale(grow, grow, pivot = card.center) {
        drawRoundRect(PanelHigh.copy(alpha = a), card.topLeft, card.size, CornerRadius(g.px(4.5f)))
        translate(card.left, card.top) {
            scale(1f / z, 1f / z, pivot = Offset.Zero) {
                val w = card.width * z
                val h = card.height * z
                val pad = g.px(ConnectStageText.PROMPT_PAD_DP)
                drawText(text.promptTitle, color = TextPrimary, topLeft = Offset(pad, pad), alpha = a)
                val rowY = pad + text.promptTitle.size.height + g.px(7f)
                drawRoundRect(TextMuted.copy(alpha = a), Offset(pad, rowY + g.px(1f)), Size(g.px(8f), g.px(8f)), CornerRadius(g.px(1.5f)), style = p.checkbox)
                drawText(text.promptAlways, color = TextMuted, topLeft = Offset(pad + g.px(14f), rowY), alpha = a)

                val by = h - pad - text.ok.size.height
                val okX = w - pad - text.ok.size.width
                val cancelX = okX - g.px(16f) - text.cancel.size.width
                val down = span(t, ConnectTimeline.TAP, ConnectTimeline.TAP + 60f) * (1f - leave)
                if (down > 0f) {
                    drawRoundRect(
                        Gold.copy(alpha = 0.18f * down * a),
                        Offset(okX - g.px(8f), by - g.px(5f)),
                        Size(text.ok.size.width + g.px(16f), text.ok.size.height + g.px(10f)),
                        CornerRadius(g.px(6f)),
                    )
                }
                drawText(text.cancel, color = TextMuted, topLeft = Offset(cancelX, by), alpha = a)
                drawText(text.ok, color = Gold, topLeft = Offset(okX, by), alpha = a)
            }
        }
    }
}

/** The fingertip's two visits: a quick, quiet one to Scan USB Camera, then a slower one to OK. */
private fun DrawScope.drawTouch(g: ConnectStageGeometry, p: ConnectStagePaints, t: Float) {
    drawFingertip(g, p, t, g.scanBar.center, ConnectTimeline.SCAN_FINGER_IN, ConnectTimeline.SCAN_TAP, ConnectTimeline.SCAN_UP, 0.8f)
    drawFingertip(g, p, t, okCenter(g), ConnectTimeline.FINGER_IN, ConnectTimeline.TAP, ConnectTimeline.TAP_UP, 1f)
}

/** Drifts in over [target], presses (the contact patch spreads), lifts and leaves. */
private fun DrawScope.drawFingertip(
    g: ConnectStageGeometry,
    p: ConnectStagePaints,
    t: Float,
    target: Offset,
    arriveAt: Float,
    tap: Float,
    up: Float,
    strength: Float,
) {
    val arrive = eased(t, arriveAt, tap - 40f, CameraMove)
    val leave = eased(t, up + 60f, up + 380f, Appear)
    val shown = span(t, arriveAt, arriveAt + 160f) * (1f - leave) * strength
    if (shown <= 0f) return
    val fromX = target.x + g.px(16f)
    val fromY = target.y + g.px(22f)
    val x = lerp(lerp(fromX, target.x, arrive), fromX, leave)
    val y = lerp(lerp(fromY, target.y, arrive), fromY, leave)
    val down = span(t, tap - 40f, tap) - span(t, up, up + 60f)
    val r = g.px(5.2f) * (1f + 0.12f * down)
    drawCircle(TextPrimary.copy(alpha = (0.12f + 0.10f * down) * shown), r, Offset(x, y))
    drawCircle(TextPrimary.copy(alpha = 0.30f * shown), r, Offset(x, y), style = p.fine)
}

/** Centre of the OK button in world units. */
private fun okCenter(g: ConnectStageGeometry): Offset = Offset(
    g.promptCard.right - g.px(ConnectStageText.PROMPT_PAD_DP + 6f) / g.promptZoom,
    g.promptCard.bottom - g.px(ConnectStageText.PROMPT_PAD_DP + 5f) / g.promptZoom,
)
