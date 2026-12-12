package com.ilfforever.fujisync.ui.transfer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconScan
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** Transfer's second card: scan a recipe screenshot, pictured as a recipe screenshot being read. */
@Composable
internal fun TransferScanCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .clickable(onClick = onClick),
    ) {
        ScreenshotScanArt(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-6).dp, y = 8.dp)
                .rotate(5f),
        )
        Icon(
            IconScan,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 14.dp, top = 14.dp).size(22.dp),
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 12.dp, end = 92.dp)) {
            Text(text = "Scan a screenshot", fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 21.sp, color = TextPrimary)
            Text(
                text = "Reads the settings off any recipe image",
                fontFamily = SansFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = TextMuted,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
    }
}
