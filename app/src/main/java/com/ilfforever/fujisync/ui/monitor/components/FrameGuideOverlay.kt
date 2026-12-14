package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.monitor.FrameGuide
import com.ilfforever.fujisync.data.monitor.GuideRect
import com.ilfforever.fujisync.data.monitor.guideRect

private val Mask = Color.Black.copy(alpha = 0.55f)
private val GuideLine = Color.White.copy(alpha = 0.8f)
private val GridLine = Color.White.copy(alpha = 0.45f)

/**
 * A crop guide and thirds grid drawn over the picture. Outside the crop is darkened; the
 * grid divides the crop when one is on, otherwise the whole picture.
 */
@Composable
internal fun FrameGuideOverlay(guide: FrameGuide, thirds: Boolean, modifier: Modifier = Modifier) {
    if (guide.aspect == null && !thirds) return
    Canvas(modifier = modifier.fillMaxSize()) {
        val area = guide.aspect?.let { guideRect(size.width, size.height, it) }
            ?: GuideRect(0f, 0f, size.width, size.height)
        val hairline = 1.dp.toPx()
        if (guide.aspect != null) {
            // Darken the four sides outside the crop, then outline it.
            drawRect(Mask, Offset.Zero, Size(size.width, area.top))
            drawRect(Mask, Offset(0f, area.top + area.height), Size(size.width, size.height - area.top - area.height))
            drawRect(Mask, Offset(0f, area.top), Size(area.left, area.height))
            drawRect(Mask, Offset(area.left + area.width, area.top), Size(size.width - area.left - area.width, area.height))
            drawRect(GuideLine, Offset(area.left, area.top), Size(area.width, area.height), style = Stroke(hairline))
        }
        if (thirds) {
            for (i in 1..2) {
                val x = area.left + area.width * i / 3f
                val y = area.top + area.height * i / 3f
                drawLine(GridLine, Offset(x, area.top), Offset(x, area.top + area.height), hairline)
                drawLine(GridLine, Offset(area.left, y), Offset(area.left + area.width, y), hairline)
            }
        }
    }
}
