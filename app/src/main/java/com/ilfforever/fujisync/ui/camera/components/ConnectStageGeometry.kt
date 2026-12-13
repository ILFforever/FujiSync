package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.unit.Density

/**
 * Where everything sits in the connect scene, in world units (1 world px = 1 screen px at the
 * wide shot). The phone stands on the left; the camera, seen from the back, on the right, its
 * USB-C door on the left flank facing the phone as on an X-H2. Also holds the close-up framings
 * the virtual camera moves between. Built once per size inside drawWithCache.
 */
internal class ConnectStageGeometry(val size: Size, density: Density) {
    /** Pixels per dp. */
    val unit = density.density

    fun px(dp: Float): Float = dp * unit

    // Camera body. The finder hump and the top dial rise above [camera.top].
    val camera: Rect
    val hump: Path = Path()
    val eyecup: Rect
    val lcd: Rect
    val grip: Rect
    val dial: Rect
    val joystick: Offset
    val qButton: Offset
    val lamp: Offset
    val port: Offset
    val portDoor: Rect

    // Phone, upright.
    val phone: Rect
    val screen: Rect
    val phonePort: Offset

    // Cable route from the phone's port to the camera's port, and a measure to trim it.
    val cable: Path = Path()
    val cableMeasure: PathMeasure = PathMeasure()
    val cableLength: Float
    val cableTrimmed: Path = Path()

    /** Plug, from cable end to the tip of the metal tongue. */
    val plugLength = px(15f)
    val tongueLength = px(3.5f)

    // Framings: centre and zoom for the rear screen, the app's Scan button, and the prompt.
    val wideCenter: Offset
    val lcdCenter: Offset
    val lcdZoom: Float
    val appCenter: Offset
    val appZoom: Float
    val promptCenter: Offset
    val promptZoom: Float

    /** The prompt card on the phone screen, in world units. */
    val promptCard: Rect

    /** FujiSync's Scan USB Camera button along the bottom of the phone screen. */
    val scanBar: Rect

    init {
        val w = size.width
        val h = size.height
        wideCenter = Offset(w / 2f, h / 2f)

        val phoneH = h * 0.70f
        val phoneW = phoneH * 0.47f
        val phoneLeft = w * 0.085f
        val phoneTop = h * 0.09f
        phone = Rect(phoneLeft, phoneTop, phoneLeft + phoneW, phoneTop + phoneH)
        val bezel = px(2.4f)
        screen = Rect(phone.left + bezel, phone.top + bezel, phone.right - bezel, phone.bottom - bezel)
        phonePort = Offset(phone.center.x, phone.bottom)

        val camW = w * 0.50f
        val camH = camW * 0.58f
        val camRight = w - w * 0.06f
        val camTop = h * 0.31f
        camera = Rect(camRight - camW, camTop, camRight, camTop + camH)

        // Finder hump, a touch left of centre seen from the back, with its rubber eyecup.
        val humpC = camera.left + camW * 0.45f
        val humpH = camH * 0.30f
        hump.moveTo(humpC - camW * 0.17f, camTop + 1f)
        hump.cubicTo(humpC - camW * 0.15f, camTop - humpH * 0.2f, humpC - camW * 0.12f, camTop - humpH, humpC - camW * 0.09f, camTop - humpH)
        hump.lineTo(humpC + camW * 0.09f, camTop - humpH)
        hump.cubicTo(humpC + camW * 0.12f, camTop - humpH, humpC + camW * 0.15f, camTop - humpH * 0.2f, humpC + camW * 0.17f, camTop + 1f)
        hump.close()
        eyecup = Rect(humpC - camW * 0.11f, camTop - humpH * 0.62f, humpC + camW * 0.11f, camTop + camH * 0.17f)

        // Rear screen, 3:2, left of centre and low, as on the X-H2.
        val lcdW = camW * 0.56f
        val lcdH = lcdW / 1.5f
        val lcdLeft = camera.left + camW * 0.07f
        val lcdBottom = camera.bottom - camH * 0.08f
        lcd = Rect(lcdLeft, lcdBottom - lcdH, lcdLeft + lcdW, lcdBottom)

        grip = Rect(camera.right - camW * 0.17f, camera.top + camH * 0.06f, camera.right - camW * 0.025f, camera.bottom - camH * 0.10f)
        dial = Rect(camera.right - camW * 0.22f, camTop - px(4.5f), camera.right - camW * 0.06f, camTop + px(2f))
        joystick = Offset(camera.left + camW * 0.73f, camera.top + camH * 0.42f)
        qButton = Offset(camera.left + camW * 0.73f, camera.top + camH * 0.70f)
        lamp = Offset(camera.left + camW * 0.66f, camera.top + camH * 0.14f)
        port = Offset(camera.left, camera.top + camH * 0.46f)
        portDoor = Rect(camera.left - px(1.2f), port.y - px(9f), camera.left + px(1.5f), port.y + px(9f))

        // Route: down out of the phone, along the bottom of the frame, up and level into the
        // camera's flank. Stops short of the port by the plug length.
        val start = Offset(phonePort.x, phonePort.y + plugLength - tongueLength)
        val floor = h - px(10f)
        val end = Offset(port.x - plugLength + tongueLength, port.y)
        cable.moveTo(start.x, start.y)
        cable.cubicTo(start.x, floor - px(4f), start.x + px(8f), floor, start.x + px(30f), floor)
        cable.cubicTo(end.x - px(4f), floor, end.x - px(30f), end.y, end.x, end.y)
        cableMeasure.setPath(cable, false)
        cableLength = cableMeasure.length

        lcdCenter = lcd.center
        lcdZoom = minOf(w * 0.86f / lcd.width, h * 0.86f / lcd.height)

        val cardH = screen.height * 0.36f
        val cardTop = screen.top + screen.height * 0.38f
        promptCard = Rect(screen.left + px(3f), cardTop, screen.right - px(3f), cardTop + cardH)
        promptCenter = Offset(screen.center.x, promptCard.center.y - px(2f))
        promptZoom = minOf(w * 0.60f / screen.width, h * 0.92f / (promptCard.height + px(24f)))

        val barPad = px(4.5f)
        val barH = px(9f)
        val barTop = screen.bottom - barPad - barH - px(2f)
        scanBar = Rect(screen.left + barPad, barTop, screen.right - barPad, barTop + barH)
        // The lower half of the phone screen: slot board, Scan button, room for the fingertip.
        appZoom = minOf(promptZoom * 0.86f, h * 0.9f / (screen.height * 0.62f))
        // Button about three quarters of the way down the frame.
        appCenter = Offset(screen.center.x, scanBar.center.y - h * 0.26f / appZoom)
    }
}
