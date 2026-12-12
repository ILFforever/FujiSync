package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.Appear
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.eased
import com.ilfforever.fujisync.ui.theme.Gold

/**
 * The camera from the back, as a black X-H2: finder hump and eyecup, rear command dial, thumb
 * grip, joystick and Q button, the indicator lamp, the USB-C door on the left flank, and the
 * rear screen carrying the menu (see drawCameraMenu). Lit from the top left: a rim of light on
 * the upper edges, a soft contact shadow below.
 */
internal fun DrawScope.drawCameraRear(g: ConnectStageGeometry, p: ConnectStagePaints, text: ConnectStageText, t: Float) {
    val cam = g.camera

    drawSoftShadow(g, p, cam.left + g.px(6f), cam.right - g.px(6f), cam.bottom)

    // Rear command dial peeking over the top right, knurled.
    val dial = g.dial
    drawRoundRect(BodyMid, dial.topLeft, dial.size, CornerRadius(g.px(1.5f)))
    var k = dial.left + g.px(1.6f)
    while (k < dial.right - g.px(1f)) {
        drawLine(Knurl, Offset(k, dial.top + g.px(0.8f)), Offset(k, dial.bottom - g.px(1.5f)), g.px(0.7f))
        k += g.px(2.2f)
    }

    // Strap lug on the left shoulder.
    drawRoundRect(BodyMid, Offset(cam.left - g.px(2f), cam.top + g.px(5f)), Size(g.px(4f), g.px(7f)), CornerRadius(g.px(1.5f)))

    // Finder hump, then the body, both with a rim of light along the top.
    drawPath(g.hump, p.hump)
    val radius = CornerRadius(g.px(6f))
    drawRoundRect(p.body, cam.topLeft, cam.size, radius)
    drawLine(p.rim, Offset(cam.left + g.px(5f), cam.top + g.px(0.6f)), Offset(cam.right - g.px(5f), cam.top + g.px(0.6f)), g.px(0.8f))
    drawLine(p.rim, Offset(cam.left + g.px(0.6f), cam.top + g.px(5f)), Offset(cam.left + g.px(0.6f), cam.bottom - g.px(6f)), g.px(0.6f))
    // Seam between the metal top plate and the leatherette.
    val seam = cam.top + cam.height * 0.22f
    drawLine(Color.Black.copy(alpha = 0.45f), Offset(cam.left + g.px(3f), seam), Offset(cam.right - g.px(3f), seam), g.px(0.7f))

    // Thumb grip.
    drawRoundRect(p.grip, g.grip.topLeft, g.grip.size, CornerRadius(g.px(5f)))
    drawLine(p.rim, Offset(g.grip.left + g.px(0.6f), g.grip.top + g.px(5f)), Offset(g.grip.left + g.px(0.6f), g.grip.bottom - g.px(5f)), g.px(0.6f))

    // Eyecup: rubber surround and the dark finder window.
    val cup = g.eyecup
    drawRoundRect(Rubber, cup.topLeft, cup.size, CornerRadius(g.px(4f)))
    drawRoundRect(Glass, Offset(cup.left + cup.width * 0.2f, cup.top + cup.height * 0.22f), Size(cup.width * 0.6f, cup.height * 0.5f), CornerRadius(g.px(2f)))
    drawLine(p.rim, Offset(cup.left + g.px(3f), cup.top + g.px(0.6f)), Offset(cup.right - g.px(3f), cup.top + g.px(0.6f)), g.px(0.6f))

    // Controls: joystick, Q button, two small buttons by the dial.
    drawCircle(Rubber, g.px(4.4f), g.joystick)
    drawCircle(BodyHi, g.px(3f), g.joystick)
    drawCircle(p.rim, g.px(3f), g.joystick, style = p.fine)
    drawCircle(BodyHi, g.px(2.6f), g.qButton)
    drawCircle(p.rim, g.px(2.6f), g.qButton, style = p.fine)
    for (i in 0..1) {
        val c = Offset(cam.right - cam.width * (0.27f - i * 0.1f), cam.top + cam.height * 0.12f)
        drawCircle(BodyHi, g.px(2.2f), c)
    }

    // Indicator lamp: lights gold once the cable is home, as the camera does on a USB link.
    val lamp = eased(t, ConnectTimeline.LAMP_ON, ConnectTimeline.LAMP_ON + 160f, Appear)
    drawCircle(Glass, g.px(1.4f), g.lamp)
    if (lamp > 0f) {
        drawCircle(Gold.copy(alpha = 0.22f * lamp), g.px(3.4f), g.lamp)
        drawCircle(Gold.copy(alpha = lamp), g.px(1.2f), g.lamp)
    }

    // USB-C door on the left flank, its port opening, and a hinge line.
    val door = g.portDoor
    drawRoundRect(BodyLo, door.topLeft, door.size, CornerRadius(g.px(1f)))
    drawRoundRect(Glass, Offset(g.port.x - g.px(0.8f), g.port.y - g.px(2.4f)), Size(g.px(1.8f), g.px(4.8f)), CornerRadius(g.px(1f)))

    // Rear screen: bezel, black glass, the menu, then the glass sheen over it.
    val lcd = g.lcd
    drawRoundRect(Rubber, Offset(lcd.left - g.px(2f), lcd.top - g.px(2f)), Size(lcd.width + g.px(4f), lcd.height + g.px(4f)), CornerRadius(g.px(3f)))
    drawRect(Glass, lcd.topLeft, lcd.size)
    // Once step 1 is done the backlight eases down, so the menu stops competing for attention.
    val dimmed = 1f - 0.5f * eased(t, ConnectTimeline.PULL_WIDE_START, ConnectTimeline.PULL_WIDE_END, Appear)
    val on = eased(t, ConnectTimeline.LCD_WAKE_START, ConnectTimeline.LCD_WAKE_END, Appear) * dimmed
    drawCameraMenu(g, p, text, t, on)
    drawRect(p.lcdSheen, lcd.topLeft, lcd.size)
}

/** A soft contact shadow along [bottom]: a few widening, faint layers instead of a blur. */
internal fun DrawScope.drawSoftShadow(g: ConnectStageGeometry, p: ConnectStagePaints, left: Float, right: Float, bottom: Float) {
    for (i in 0 until 4) {
        val spread = g.px(2f + i * 2.5f)
        drawRoundRect(
            p.shadow,
            Offset(left - spread, bottom - g.px(2f)),
            Size(right - left + spread * 2, g.px(3f) + spread),
            CornerRadius(spread + g.px(2f)),
        )
    }
}
