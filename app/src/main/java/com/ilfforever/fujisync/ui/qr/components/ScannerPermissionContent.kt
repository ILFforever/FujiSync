package com.ilfforever.fujisync.ui.qr.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconCamera
import com.ilfforever.fujisync.ui.components.IconClose
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** Shown before camera access is granted. Uses the app theme, since there is no camera picture behind it. */
@Composable
internal fun ScannerPermissionContent(
    onClose: () -> Unit,
    onRequestPermission: () -> Unit,
    onOpenImage: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(IconClose, contentDescription = "Close", tint = TextPrimary, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = "Scan a QR code",
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.8).sp,
                color = TextPrimary,
            )
            Text(
                text = "From another FujiSync user",
                fontFamily = SansFamily,
                fontSize = 15.sp,
                color = TextMuted,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(PanelLow),
                contentAlignment = Alignment.Center,
            ) {
                Icon(IconCamera, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
            }
            Text(
                text = "Camera access",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                color = TextPrimary,
            )
            Text(
                text = "FujiSync needs the camera to read a recipe QR code. Nothing is recorded or kept.",
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
            )
            Spacer(Modifier.height(2.dp))
            PrimaryCTA(label = "Allow camera", onClick = onRequestPermission)
            Text(
                text = "Choose a photo instead",
                fontFamily = SansFamily,
                fontSize = 15.sp,
                color = Gold,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenImage)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}
