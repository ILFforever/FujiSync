package com.ilfforever.fujisync.ui.nav

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconRefresh
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Camera state at the foot of the tablet rail: the model and link when a camera is on the
 * cable, with a reconnect button, or a plain "no camera" when it isn't. On a phone this
 * lives in the top bar, which tablets don't show.
 */
@Composable
internal fun RailCameraFoot(
    connected: Boolean,
    cameraModel: String,
    onReconnect: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (connected) {
            Text(
                text = cameraModel.uppercase(),
                fontFamily = MonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                letterSpacing = 0.6.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "USB-C",
                fontFamily = MonoFamily,
                fontSize = 8.5.sp,
                letterSpacing = 1.sp,
                color = TextMuted,
            )
            Spacer(Modifier.height(6.dp))
            IconButton(onClick = onReconnect, modifier = Modifier.size(32.dp)) {
                Icon(
                    IconRefresh,
                    contentDescription = "Reconnect",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            Text(
                text = "NO CAMERA",
                fontFamily = MonoFamily,
                fontSize = 8.5.sp,
                letterSpacing = 1.sp,
                color = TextDim,
                textAlign = TextAlign.Center,
            )
        }
    }
}
