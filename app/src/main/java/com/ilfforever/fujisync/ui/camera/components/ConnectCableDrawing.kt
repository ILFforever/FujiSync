package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.Appear
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.CableCarry
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.eased
import kotlin.math.atan2

/**
 * Step 2. A USB-C plug goes into the phone (a short push, then still), the far plug is carried
 * across along the bottom of the frame and lined up with the camera's door, pauses, and clicks
 * home: it passes its mark by a hair and settles back. Drawn before the phone and camera so the
 * metal tongues disappear into the ports.
 */
internal fun DrawScope.drawCable(g: ConnectStageGeometry, p: ConnectStagePaints, t: Float) {
    val inPhone = eased(t, ConnectTimeline.PHONE_PLUG_START, ConnectTimeline.PHONE_PLUG_END, Appear)
    if (inPhone <= 0f) return

    // Phone end: rises into the port from a few dp below, pointing up.
    val gap = g.tongueLength + g.px(2.5f)
    val phoneEnd = Offset(g.phonePort.x, g.phonePort.y + g.plugLength - g.tongueLength + (1f - inPhone) * gap)

    // Far end: carried along the route, then seated. Distance runs past the end of the path
    // for the seat, along the path's final (level) direction.
    val carry = eased(t, ConnectTimeline.CABLE_START, ConnectTimeline.CABLE_END, CableCarry)
    val seat = if (t < ConnectTimeline.SEAT_START) 0f else ConnectTimeline.seat(t)
    val travel = (g.cableLength - gap) * carry + gap * seat
    val alongPath = travel.coerceAtMost(g.cableLength)

    val a = minOf(1f, inPhone * 3f)
    val ink = CableInk.copy(alpha = a)
    if (alongPath > 0f) {
        g.cableTrimmed.reset()
        g.cableMeasure.getSegment(0f, alongPath, g.cableTrimmed, true)
        translate(left = g.px(0.6f), top = g.px(1.8f)) {
            drawPath(g.cableTrimmed, p.shadow.copy(alpha = p.shadow.alpha * 1.6f * a), style = p.cableShadow)
        }
        drawPath(g.cableTrimmed, ink, style = p.cable)
        translate(left = -g.px(0.5f), top = -g.px(0.5f)) {
            drawPath(g.cableTrimmed, p.rim.copy(alpha = p.rim.alpha * a), style = p.cableShine)
        }
    }

    drawPlug(g, p, phoneEnd, -90f, a)
    if (alongPath <= 0f) return

    // Leading plug at the tip, turned to the cable's direction.
    val tip = g.cableMeasure.getPosition(alongPath)
    val dir = g.cableMeasure.getTangent(alongPath)
    val extra = if (alongPath >= g.cableLength) travel - g.cableLength else 0f
    val back = Offset(tip.x + dir.x * extra, tip.y + dir.y * extra)
    if (extra > 0f) drawLine(ink, tip, back, p.cable.width)
    val degrees = Math.toDegrees(atan2(dir.y, dir.x).toDouble()).toFloat()
    drawPlug(g, p, back, degrees, a)
}

/**
 * One USB-C plug. [back] is where the cable meets it; it points along [degrees]. Strain relief,
 * a moulded housing lit from above, and the bright metal tongue.
 */
private fun DrawScope.drawPlug(g: ConnectStageGeometry, p: ConnectStagePaints, back: Offset, degrees: Float, a: Float) {
    rotate(degrees, pivot = back) {
        translate(back.x, back.y) {
            val relief = g.px(3.5f)
            val housingEnd = g.plugLength - g.tongueLength
            drawRoundRect(CableInk.copy(alpha = a), Offset(0f, -g.px(2f)), Size(relief + g.px(1f), g.px(4f)), CornerRadius(g.px(1f)))
            drawRoundRect(p.housing, Offset(relief, -g.px(3.25f)), Size(housingEnd - relief, g.px(6.5f)), CornerRadius(g.px(1.6f)), alpha = a)
            drawRoundRect(p.tongue, Offset(housingEnd - g.px(0.3f), -g.px(2.1f)), Size(g.tongueLength + g.px(0.3f), g.px(4.2f)), CornerRadius(g.px(1.2f)), alpha = a)
        }
    }
}
