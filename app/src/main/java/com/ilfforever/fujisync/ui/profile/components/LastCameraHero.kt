package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconMoreVertical
import com.ilfforever.fujisync.ui.components.IconUSB
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * My cameras' lead card: the camera connected now, or the last one seen. Nickname and plug
 * state top-left, the model large bottom-left, the photo right, firmware and USB ID beneath.
 */
@Composable
internal fun LastCameraHero(
    camera: ProfileCameraUi,
    onOpenMenu: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(176.dp)) {
            CameraHeroImage(camera.model)
            Column(modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp, end = 150.dp)) {
                Text(
                    text = camera.nickname,
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = IconUSB,
                        contentDescription = null,
                        tint = if (camera.connected) Gold else TextDim,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (camera.connected) "Plugged in" else "Not plugged in",
                        fontFamily = SansFamily,
                        fontSize = 13.sp,
                        color = if (camera.connected) Gold else TextDim,
                    )
                }
            }
            Text(
                text = camera.model,
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                letterSpacing = (-0.8).sp,
                color = TextPrimary,
                maxLines = 1,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 14.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenMenu),
                contentAlignment = Alignment.Center,
            ) {
                Icon(IconMoreVertical, contentDescription = "Camera options", tint = TextMuted, modifier = Modifier.size(18.dp))
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Border))
        Row(modifier = Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
            CameraFactCell(label = "Firmware", value = camera.firmware.ifBlank { "Unknown" }, first = true)
            CameraFactCell(label = "USB ID", value = shortSerial(camera.serial))
        }
    }
}
