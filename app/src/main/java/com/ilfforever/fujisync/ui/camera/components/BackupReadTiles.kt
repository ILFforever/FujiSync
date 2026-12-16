package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Progress while a backup reads the camera: one small tile per slot, gold once read and
 * outlined while being read, with a plain line saying which slot is being read.
 */
@Composable
internal fun BackupReadTiles(
    slotCount: Int,
    /** The slot being read, or -1 while the camera session is opening. */
    currentSlotIndex: Int,
    modifier: Modifier = Modifier,
) {
    val current = currentSlotIndex.coerceIn(-1, slotCount - 1)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .padding(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(slotCount) { index ->
                ReadTile(
                    label = "C${index + 1}",
                    read = index < current,
                    active = index == current,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text(
            text = if (current >= 0) "Reading C${current + 1} from the camera" else "Opening the camera",
            fontFamily = SansFamily,
            fontSize = 14.sp,
            color = TextPrimary,
            modifier = Modifier.padding(start = 2.dp, top = 12.dp, bottom = 2.dp),
        )
    }
}

@Composable
private fun ReadTile(label: String, read: Boolean, active: Boolean, modifier: Modifier) {
    val fill by animateColorAsState(
        targetValue = if (read) Gold else PanelHigh,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "read-tile-fill",
    )
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(fill)
            .border(1.dp, if (active) Gold else Color.Transparent, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = when {
                read -> Bg
                active -> TextPrimary
                else -> TextDim
            },
        )
    }
}
