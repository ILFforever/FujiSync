package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.util.lerp
import com.ilfforever.fujisync.ui.camera.components.ConnectTimeline.CameraMove
import kotlin.math.ln
import kotlin.math.exp

/**
 * The virtual camera over the scene: where it looks ([x], [y], world units) and how close
 * ([zoom]). One instance lives in the draw cache and is updated in place every frame, so moving
 * the camera allocates nothing. Framings, in order: wide, push in on the rear screen, pull back
 * to wide for the whole cable step, in on the phone's Scan button, a short drift up to the USB
 * prompt as it appears, and back out wide for the connected frame.
 */
internal class ConnectViewport {
    var x = 0f
        private set
    var y = 0f
        private set
    var zoom = 1f
        private set

    fun update(t: Float, g: ConnectStageGeometry) {
        val wide = g.wideCenter
        when {
            t < ConnectTimeline.PUSH_LCD_START -> set(wide, 1f)
            t < ConnectTimeline.PULL_WIDE_START ->
                move(t, ConnectTimeline.PUSH_LCD_START, ConnectTimeline.PUSH_LCD_END, wide, 1f, g.lcdCenter, g.lcdZoom)
            t < ConnectTimeline.MOVE_PHONE_START ->
                move(t, ConnectTimeline.PULL_WIDE_START, ConnectTimeline.PULL_WIDE_END, g.lcdCenter, g.lcdZoom, wide, 1f)
            t < ConnectTimeline.FRAME_PROMPT_START ->
                move(t, ConnectTimeline.MOVE_PHONE_START, ConnectTimeline.MOVE_PHONE_END, wide, 1f, g.appCenter, g.appZoom)
            t < ConnectTimeline.PULL_END_START ->
                move(t, ConnectTimeline.FRAME_PROMPT_START, ConnectTimeline.FRAME_PROMPT_END, g.appCenter, g.appZoom, g.promptCenter, g.promptZoom)
            else ->
                move(t, ConnectTimeline.PULL_END_START, ConnectTimeline.PULL_END_END, g.promptCenter, g.promptZoom, wide, 1f)
        }
    }

    private fun set(c: Offset, z: Float) {
        x = c.x
        y = c.y
        zoom = z
    }

    /** Zoom moves in log space so a push in and a pull out feel like the same speed. */
    private fun move(t: Float, start: Float, end: Float, from: Offset, fromZoom: Float, to: Offset, toZoom: Float) {
        val p = ConnectTimeline.eased(t, start, end, CameraMove)
        x = lerp(from.x, to.x, p)
        y = lerp(from.y, to.y, p)
        zoom = exp(lerp(ln(fromZoom), ln(toZoom), p))
    }
}
