package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.camera.PhonePower
import com.ilfforever.fujisync.ui.components.IconBatteryCharging
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Shown above the scan button after a scan found no camera while the phone is plugged into
 * something. It stays until it is closed, the cable comes out, or the next scan.
 */
@Composable
internal fun NoCameraHint(
    /** What the phone is plugged into; never [PhonePower.None]. */
    power: PhonePower,
    onDismiss: () -> Unit,
    onHowToFix: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val shape = RoundedCornerShape(16.dp)
    val computer = power == PhonePower.Computer
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PanelHigh)
            .border(1.dp, BorderStrong, shape)
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Icon(
                IconBatteryCharging,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.padding(top = 1.dp).size(22.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (computer) "Your phone is plugged into a computer" else "No camera found, but your phone is charging",
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = TextPrimary,
                )
                Text(
                    text = if (computer) {
                        "Unplug it there and connect it to the camera instead."
                    } else {
                        "If it's plugged into the camera, unplug the cable and plug it back in until the camera screen goes dark."
                    },
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextMuted,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            HintAction(label = "How to fix", color = TextMuted, onClick = onHowToFix)
            HintAction(label = "Got it", color = Gold, bold = true) {
                FujiHaptics.perform(context, view, FujiHapticEffect.SheetDismiss)
                onDismiss()
            }
        }
    }
}

@Composable
private fun HintAction(label: String, color: Color, bold: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = SansFamily,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 14.sp,
            color = color,
        )
    }
}
