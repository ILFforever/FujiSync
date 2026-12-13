package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconCoffee
import com.ilfforever.fujisync.ui.components.IconExternal
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The top of Support: the spinning coin picture with a small "hi there" note and a coffee
 * sticker around it, then the developer's handle (opens GitHub) and a short credit line.
 */
@Composable
internal fun SupportHero(
    handle: String,
    onOpenProfile: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(width = 260.dp, height = 210.dp), contentAlignment = Alignment.Center) {
            SupportCoinAvatar(diameter = 168.dp)
            Text(
                text = "hi there",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                color = TextPrimary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-6).dp, y = 14.dp)
                    .rotate(6f)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 4.dp))
                    .background(PanelHigh)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 22.dp, y = (-18).dp)
                    .rotate(10f)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PanelHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(IconCoffee, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenProfile)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "@$handle", fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = Gold)
            Spacer(Modifier.width(6.dp))
            Icon(IconExternal, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
        }
        Text(text = "Made FujiSync", fontFamily = SansFamily, fontSize = 12.sp, color = TextDim)
    }
}
