package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** A short note about where things stand, and the one action that moves it on, if any. */
internal data class MonitorNotice(
    val title: String,
    val body: String,
    val detail: List<String> = emptyList(),
    val action: String? = null,
)

private val Steps = listOf(
    "Set the USB mode to webcam" to "Find it in the camera's connection settings. No firmware mod is needed.",
    "Use a cable that carries data" to "Charge-only USB-C cables will not show the camera.",
    "Plug the camera into the phone" to "The picture appears about 2 seconds after it connects.",
)

/** Shown whenever there is no picture to show: the three setup steps and the current notice. */
@Composable
internal fun MonitorSetupGuide(
    notice: MonitorNotice,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "Your phone\nas a monitor.",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                lineHeight = 38.sp,
                color = TextPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "See what the camera sees over a USB-C cable. It only reads the picture and never changes a camera setting.",
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = TextMuted,
            )
            Spacer(Modifier.height(24.dp))
            NoticePanel(notice)
            Spacer(Modifier.height(24.dp))
            SectionLabel("The steps")
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(PanelLow).padding(vertical = 6.dp),
            ) {
                Steps.forEachIndexed { index, (title, body) -> StepRow(index + 1, title, body) }
            }
            Spacer(Modifier.height(24.dp))
        }
        if (notice.action != null) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).navigationBarsPadding()) {
                PrimaryCTA(label = notice.action, onClick = onAction)
            }
        }
    }
}

@Composable
private fun NoticePanel(notice: MonitorNotice) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PanelLow)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(notice.title, fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextPrimary)
        Text(notice.body, fontFamily = SansFamily, fontSize = 13.sp, lineHeight = 19.sp, color = TextMuted)
        notice.detail.forEach { line ->
            Text(line, fontFamily = MonoFamily, fontSize = 12.sp, lineHeight = 17.sp, color = TextDim)
        }
    }
}

@Composable
private fun StepRow(number: Int, title: String, body: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(
            text = number.toString(),
            fontFamily = MonoFamily,
            fontSize = 13.sp,
            color = Gold,
            modifier = Modifier.width(22.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = TextPrimary)
            Text(body, fontFamily = SansFamily, fontSize = 13.sp, lineHeight = 18.sp, color = TextMuted)
        }
    }
}

