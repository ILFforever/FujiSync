package com.ilfforever.fujisync.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

// Line icons for the Profile and Transfer pages. Same 24-unit grid and stroke as FujiIcons.kt;
// kept in their own file so that one stays a readable size.
private fun toolIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

private fun ImageVector.Builder.line(d: String) = addPath(
    pathData = addPathNodes(d),
    fill = null,
    stroke = SolidColor(Color.Black),
    strokeLineWidth = 1.6f,
    strokeLineCap = StrokeCap.Round,
    strokeLineJoin = StrokeJoin.Round,
)

private fun ring(cx: Float, cy: Float, r: Float) =
    "M${cx - r} $cy a$r $r 0 1 0 ${2 * r} 0 a$r $r 0 1 0 -${2 * r} 0"

val IconSettings = toolIcon("Settings") {
    line(ring(12f, 12f, 3f))
    line("M12 3.5v2.5M12 18v2.5M3.5 12H6M18 12h2.5M6 6l1.8 1.8M16.2 16.2L18 18M6 18l1.8-1.8M16.2 7.8L18 6")
}

val IconInfo = toolIcon("Info") {
    line(ring(12f, 12f, 8f))
    line("M12 11v5M12 8v.5")
}

val IconCoffee = toolIcon("Coffee") {
    line("M5 9h11v5a4 4 0 0 1-4 4H9a4 4 0 0 1-4-4z")
    line("M16 10.5h1.5a2 2 0 0 1 0 4H16")
    line("M8 4.5v2M11 4.5v2")
}

val IconShutter = toolIcon("Shutter") {
    line(ring(12f, 12f, 8f))
    line("M12 4l3 8M20 12l-8 3M12 20l-3-8M4 12l8-3")
}

val IconLink = toolIcon("Link") {
    line("M10 14l4-4")
    line("M8.5 11.5L7 13a3 3 0 0 0 4 4l1.5-1.5")
    line("M15.5 12.5L17 11a3 3 0 0 0-4-4l-1.5 1.5")
}

val IconDatabase = toolIcon("Database") {
    line("M5 7.5c0-1.4 3.1-2.5 7-2.5s7 1.1 7 2.5-3.1 2.5-7 2.5-7-1.1-7-2.5z")
    line("M5 7.5v9c0 1.4 3.1 2.5 7 2.5s7-1.1 7-2.5v-9")
    line("M5 12c0 1.4 3.1 2.5 7 2.5s7-1.1 7-2.5")
}

val IconShare = toolIcon("Share") {
    line("M12 4v11M8 8l4-4 4 4")
    line("M5 13v6h14v-6")
}

val IconPencilLine = toolIcon("PencilLine") {
    line("M4 20h4L19 9l-4-4L4 16z")
    line("M13.5 6.5l4 4")
}

/** Opens outside the app: a box with an arrow leaving its top-right corner. */
val IconExternal = toolIcon("External") {
    line("M18 13.5V18a1.5 1.5 0 0 1-1.5 1.5h-10A1.5 1.5 0 0 1 5 18V7.5A1.5 1.5 0 0 1 6.5 6H11")
    line("M14 4.5h5.5V10M19.5 4.5L11 13")
}
