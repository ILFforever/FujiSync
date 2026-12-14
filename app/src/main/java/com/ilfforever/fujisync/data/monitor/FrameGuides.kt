package com.ilfforever.fujisync.data.monitor

/** A rectangle in the picture's own pixels or points. */
data class GuideRect(val left: Float, val top: Float, val width: Float, val height: Float)

/**
 * The largest centered rectangle of [aspect] (width over height) inside a picture of
 * [pictureWidth] by [pictureHeight]. A narrower guide keeps the full height; a wider one the
 * full width.
 */
fun guideRect(pictureWidth: Float, pictureHeight: Float, aspect: Float): GuideRect {
    val pictureAspect = pictureWidth / pictureHeight
    return if (aspect < pictureAspect) {
        val w = pictureHeight * aspect
        GuideRect((pictureWidth - w) / 2f, 0f, w, pictureHeight)
    } else {
        val h = pictureWidth / aspect
        GuideRect(0f, (pictureHeight - h) / 2f, pictureWidth, h)
    }
}
