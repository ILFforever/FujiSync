package com.ilfforever.fujisync.ui.disclaimer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim

/**
 * The fixed bottom of the disclaimer: a hairline, the fine print when [showFinePrint], and the
 * button. While [secondsLeft] is above zero the button is greyed out and shows the count.
 */
@Composable
internal fun DisclaimerFooter(
    label: String,
    secondsLeft: Int,
    showFinePrint: Boolean,
    onAccept: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().background(Bg)) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Border))
        Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 20.dp)) {
            if (showFinePrint) {
                Text(
                    text = DisclaimerFinePrint,
                    fontFamily = SansFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = TextDim,
                    modifier = Modifier.padding(bottom = 14.dp),
                )
            }
            AcceptButton(label = label, secondsLeft = secondsLeft, onClick = onAccept)
        }
    }
}

@Composable
private fun AcceptButton(label: String, secondsLeft: Int, onClick: () -> Unit) {
    val ready = secondsLeft <= 0
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(if (ready) Gold else PanelHigh)
            .then(if (ready) Modifier.clickable(onClick = onClick) else Modifier),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = if (ready) Bg else TextDim,
        )
        if (!ready) {
            Text(
                text = "$secondsLeft",
                fontFamily = MonoFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = TextDim,
            )
        }
    }
}
