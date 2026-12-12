package com.ilfforever.fujisync.ui.qr.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.IconImage
import com.ilfforever.fujisync.ui.theme.SansFamily

private val PanelShape = RoundedCornerShape(20.dp)

/** One dark glass card at the bottom: what to do, and the way out to pick a photo instead. */
@Composable
internal fun ScannerBottomPanel(onOpenImage: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .clip(PanelShape)
            .background(CameraGlass)
            .border(1.dp, CameraGlassEdge, PanelShape),
    ) {
        Text(
            text = "Hold the code inside the frame. It imports as soon as it reads.",
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = OnCamera,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
        )
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(CameraGlassEdge))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenImage)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(IconImage, contentDescription = null, tint = CameraGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Choose a photo instead",
                fontFamily = SansFamily,
                fontSize = 15.sp,
                color = OnCamera,
                modifier = Modifier.weight(1f),
            )
            Icon(IconChevronRight, contentDescription = null, tint = OnCameraMuted, modifier = Modifier.size(14.dp))
        }
    }
}
