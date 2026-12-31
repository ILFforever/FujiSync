package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp

/** Places the content directly above its slot and reports zero height, so nothing shifts. */
internal fun Modifier.floatAbove(gap: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, 0) { placeable.place(0, -placeable.height - gap.roundToPx()) }
}
