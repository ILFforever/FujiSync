package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** A 54dp settings row with a title and a − value + pill on the right. */
@Composable
internal fun SettingStepperRow(
    title: String,
    value: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(54.dp).padding(start = 16.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Row(
            modifier = Modifier.height(34.dp).clip(RoundedCornerShape(17.dp)).background(PanelHigh),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepperSign(sign = "−", enabled = canDecrease, label = "Fewer", onClick = onDecrease)
            Text(
                text = value,
                fontFamily = SansFamily,
                fontSize = 15.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(36.dp),
            )
            StepperSign(sign = "+", enabled = canIncrease, label = "More", onClick = onIncrease)
        }
    }
}

@Composable
private fun StepperSign(sign: String, enabled: Boolean, label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = sign, fontFamily = SansFamily, fontSize = 18.sp, color = if (enabled) Gold else TextDim)
    }
}
