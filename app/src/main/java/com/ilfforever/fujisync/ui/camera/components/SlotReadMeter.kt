package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim

/**
 * A hairline meter with one stop per slot. The gold fill moves to the next stop
 * as each slot is read, and a slot's label turns gold once it is being read.
 */
@Composable
internal fun SlotReadMeter(
    readCount: Int,
    activeIndex: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val fill by animateFloatAsState(
        targetValue = readCount.coerceIn(0, total) / total.toFloat(),
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "slot-meter-fill",
    )
    val track = Border
    val tick = BorderStrong
    val gold = Gold

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(15.dp),
        ) {
            val trackH = 2.dp.toPx()
            val w = size.width
            drawRect(color = track, topLeft = Offset.Zero, size = Size(w, trackH))
            if (fill > 0f) {
                drawRect(color = gold, topLeft = Offset.Zero, size = Size(w * fill, trackH))
            }
            // One tick at each stop, from the start of C1 to the end of C7.
            val tickTop = trackH + 6.dp.toPx()
            val tickW = 1.dp.toPx()
            val tickH = 7.dp.toPx()
            for (i in 0..total) {
                val x = ((w - tickW) * i / total)
                drawRect(color = tick, topLeft = Offset(x, tickTop), size = Size(tickW, tickH))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            repeat(total) { index ->
                val lit = index < readCount || index == activeIndex
                val color by animateColorAsState(
                    targetValue = if (lit) Gold else TextDim,
                    animationSpec = tween(200),
                    label = "slot-label-$index",
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = "C${index + 1}",
                        fontFamily = SansFamily,
                        fontSize = 12.sp,
                        color = color,
                    )
                }
            }
        }
    }
}
