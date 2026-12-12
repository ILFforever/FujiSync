package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

internal data class ConnectStepUi(val number: String, val title: String, val body: String)

/** The three things to do before FujiSync can read a camera. */
internal val ConnectSteps = listOf(
    ConnectStepUi("01", "Set USB mode", "On the camera: Set Up → Connection Setting → USB RAW CONV./BACKUP RESTORE."),
    ConnectStepUi("02", "Connect directly", "Use a USB-C data cable from phone to camera."),
    ConnectStepUi("03", "Approve access", "Accept the Android USB prompt when it appears."),
)

/** The steps as rows on one panel, used when someone opens How to connect. */
@Composable
internal fun ConnectStepsPanel(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow),
    ) {
        ConnectSteps.forEachIndexed { index, step ->
            if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Border))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(text = step.number, fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Gold)
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = step.title, fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = TextPrimary)
                    Spacer(Modifier.height(3.dp))
                    Text(text = step.body, fontFamily = SansFamily, fontSize = 13.sp, lineHeight = 19.sp, color = TextMuted)
                }
            }
        }
    }
}
