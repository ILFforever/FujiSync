package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.BackChevron
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The 52dp back bar every sub-page uses, with one status word on the right (LIVE, STARTING...)
 * so the page always says whether a picture is coming in.
 */
@Composable
internal fun MonitorTopBar(
    status: String,
    statusColor: Color,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onSettings: (() -> Unit)? = null,
    onRotate: (() -> Unit)? = null,
    onZoom: (() -> Unit)? = null,
    zoomLabel: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackChevron(onClick = onClose, modifier = Modifier.clip(RoundedCornerShape(8.dp)))
        Spacer(Modifier.weight(1f))
        if (onZoom != null) {
            // Punch-in to check focus: each tap steps whole frame, 2x, 4x.
            BarButton(text = zoomLabel?.let { "ZOOM $it" } ?: "ZOOM", clickLabel = "Change the zoom", onClick = onZoom)
            Spacer(Modifier.width(4.dp))
        }
        if (onRotate != null) {
            // Turns the page the other way up, for phones with auto-rotate off.
            BarButton(text = "ROTATE", clickLabel = "Turn the screen", onClick = onRotate)
            Spacer(Modifier.width(4.dp))
        }
        if (onSettings != null) {
            // Sideways there are no rows under the picture, so the settings open from the bar.
            BarButton(text = "SETTINGS", clickLabel = "Open Monitor settings", onClick = onSettings)
            Spacer(Modifier.width(12.dp))
        } else if (onRotate != null) {
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = status.uppercase(),
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 2.4.sp,
            color = statusColor,
            modifier = Modifier.padding(end = 4.dp),
        )
    }
}

@Composable
private fun BarButton(text: String, clickLabel: String, onClick: () -> Unit) {
    Text(
        text = text,
        fontFamily = SansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 2.4.sp,
        color = TextPrimary,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClickLabel = clickLabel, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
    )
}

/** The page title, set like the Profile sub-page titles. */
@Composable
internal fun MonitorTitle(modifier: Modifier = Modifier) {
    Text(
        text = "Fuji webcam",
        fontFamily = SansFamily,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp,
        color = TextPrimary,
        modifier = modifier.padding(start = 20.dp, top = 4.dp, bottom = 4.dp),
    )
}
