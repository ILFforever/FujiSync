package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.TextDim

private val AnimationShape = RoundedCornerShape(16.dp)

/**
 * TODO: animation showing the three connect steps (USB mode on the camera, cable from
 * phone to camera, approve the Android prompt). Placeholder until the animation is made.
 */
@Composable
internal fun ConnectStepsAnimation(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(PanelLow, AnimationShape)
            .border(1.dp, Border, AnimationShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "ANIMATION · TODO",
            fontFamily = MonoFamily,
            fontSize = 10.sp,
            letterSpacing = 2.4.sp,
            color = TextDim,
        )
    }
}
