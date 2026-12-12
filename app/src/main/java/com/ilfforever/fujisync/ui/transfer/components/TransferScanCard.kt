package com.ilfforever.fujisync.ui.transfer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconScan
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val PhoneEdge = Color(0xFF2A2623)
private val TextLineStrong = Color(0xFF3A3531)

/** Transfer's second card: scan a recipe screenshot, pictured as a tilted phone being read. */
@Composable
internal fun TransferScanCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .clickable(onClick = onClick),
    ) {
        ScreenshotPhone(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-12).dp, y = 14.dp)
                .rotate(6f),
        )
        Icon(
            IconScan,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 14.dp, top = 14.dp).size(22.dp),
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 14.dp, bottom = 12.dp, end = 86.dp)) {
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

@Composable
private fun ScreenshotPhone(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 66.dp, height = 124.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, PhoneEdge, RoundedCornerShape(10.dp))
            .background(Bg),
    ) {
        Column {
            // A warm photo block stands in for the recipe's sample image.
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF6B5638), Color(0xFF2E241A)))),
            )
            Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.fillMaxWidth(0.7f).height(4.dp).background(TextLineStrong))
                Box(Modifier.fillMaxWidth(0.9f).height(3.dp).background(PhoneEdge))
                Box(Modifier.fillMaxWidth(0.8f).height(3.dp).background(PhoneEdge))
            }
        }
        Box(
            Modifier
                .offset(y = 58.dp)
                .fillMaxWidth()
                .height(2.dp)
                .background(Gold),
        )
    }
}
