package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.ThemeState

// Real object colours: a black camera, black glass, a black cable, bright metal. These are the
// things themselves, not app UI, so they stay the same in every theme.
internal val BodyHi = Color(0xFF34312E)
internal val BodyMid = Color(0xFF1E1C1B)
internal val BodyLo = Color(0xFF121110)
internal val Rubber = Color(0xFF0C0C0B)
internal val Glass = Color(0xFF070707)
internal val Knurl = Color(0xFF45413D)
internal val LcdInk = Color(0xFFECE8E1)
internal val LcdDim = Color(0xFF75706A)
internal val LcdRule = Color(0xFF2A2826)
internal val LcdBar = Color(0xFF3A3734)
internal val LcdBarPressed = Color(0xFF55514C)
internal val CableInk = Color(0xFF262422)
internal val MetalHi = Color(0xFFDAD6D0)
internal val MetalLo = Color(0xFF8A867F)

/**
 * Brushes and strokes for the connect scene, made once per size and theme inside
 * drawWithCache. Gradients are in world coordinates so they ride along with the virtual
 * camera's zoom for free.
 */
internal class ConnectStagePaints(g: ConnectStageGeometry) {
    /** Rim light on the black objects: stronger on dark themes so they lift off the page. */
    val rim: Color = Color.White.copy(alpha = if (ThemeState.palette.isLight) 0.10f else 0.17f)
    val shadow: Color = Color.Black.copy(alpha = if (ThemeState.palette.isLight) 0.07f else 0.22f)

    val floor: Brush = Brush.verticalGradient(
        0f to PanelLow,
        1f to lerp(PanelLow, Bg, 0.75f),
        startY = 0f,
        endY = g.size.height,
    )
    val body: Brush = Brush.verticalGradient(
        0f to BodyHi,
        0.22f to BodyMid,
        1f to BodyLo,
        startY = g.camera.top,
        endY = g.camera.bottom,
    )
    val hump: Brush = Brush.verticalGradient(
        0f to BodyHi,
        1f to BodyMid,
        startY = g.camera.top - g.camera.height * 0.30f,
        endY = g.camera.top,
    )
    val grip: Brush = Brush.horizontalGradient(
        0f to Color(0xFF2A2826),
        0.35f to Color(0xFF191817),
        1f to Color(0xFF0F0E0E),
        startX = g.grip.left,
        endX = g.grip.right,
    )
    val lcdSheen: Brush = Brush.linearGradient(
        0f to Color.White.copy(alpha = 0.07f),
        0.42f to Color.Transparent,
        start = g.lcd.topLeft,
        end = Offset(g.lcd.right, g.lcd.bottom),
    )
    val phoneFrame: Brush = Brush.horizontalGradient(
        0f to Color(0xFF6A6560),
        0.12f to Color(0xFF2B2926),
        0.88f to Color(0xFF2B2926),
        1f to Color(0xFF55514C),
        startX = g.phone.left,
        endX = g.phone.right,
    )
    val phoneSheen: Brush = Brush.linearGradient(
        0f to Color.White.copy(alpha = 0.08f),
        0.38f to Color.Transparent,
        start = g.screen.topLeft,
        end = Offset(g.screen.right, g.screen.bottom),
    )

    // Plug, in its own frame: x runs from the cable end to the tongue tip, y across it.
    val housing: Brush = Brush.verticalGradient(
        0f to Color(0xFF4C4844),
        0.45f to Color(0xFF1F1D1C),
        1f to Color(0xFF2C2A28),
        startY = -g.px(3.25f),
        endY = g.px(3.25f),
    )
    val tongue: Brush = Brush.verticalGradient(
        0f to MetalHi,
        1f to MetalLo,
        startY = -g.px(2.1f),
        endY = g.px(2.1f),
    )

    val hairline = Stroke(g.px(1f))
    val ring = Stroke(g.px(1.4f))
    val checkbox = Stroke(g.px(1.2f))
    val fine = Stroke(g.px(0.6f))
    val cable = Stroke(g.px(2.6f), cap = StrokeCap.Round)
    val cableShadow = Stroke(g.px(3.4f), cap = StrokeCap.Round)
    val cableShine = Stroke(g.px(0.7f), cap = StrokeCap.Round)
}
