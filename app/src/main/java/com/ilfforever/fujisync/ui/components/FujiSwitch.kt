package com.ilfforever.fujisync.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.TextMuted

private val ToggleOffTrack: Color get() = BorderStrong

/**
 * A plain on/off switch: gold track with a dark thumb when on, a dark track with a grey thumb
 * when off. It only draws; the row around it handles the tap so the whole row is the target.
 */
@Composable
internal fun FujiSwitch(checked: Boolean, modifier: Modifier = Modifier) {
    val thumbOffset by animateDpAsState(if (checked) 18.dp else 0.dp, tween(180), label = "toggle-thumb")
    val track by animateColorAsState(if (checked) Gold else ToggleOffTrack, tween(180), label = "toggle-track")
    val thumb by animateColorAsState(if (checked) Bg else TextMuted, tween(180), label = "toggle-thumb-color")
    Box(
        modifier = modifier
            .size(width = 42.dp, height = 24.dp)
            .clip(CircleShape)
            .background(track),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .padding(start = 3.dp)
                .offset(x = thumbOffset)
                .size(18.dp)
                .clip(CircleShape)
                .background(thumb),
        )
    }
}
