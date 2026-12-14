package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import com.ilfforever.fujisync.ui.profile.components.CameraHeroImage
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** Where things stand, and the one action that moves it on, if any. */
internal data class MonitorNotice(
    val title: String,
    val body: String,
    val detail: List<String> = emptyList(),
    val model: String? = null,
    val action: String? = null,
)

private val Steps = listOf(
    "On the camera, set USB mode to USB TETHER SHOOTING AUTO.",
    "Use a USB-C cable that carries data, not one made only for charging.",
    "Plug the camera into the phone. The picture opens by itself.",
)

/** Shown whenever there is no picture: an intro, the status panel and the three setup steps. */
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
                text = "See what the camera sees and how it is exposing, to frame a shot from the phone. FujiSync shows the picture and the readouts and changes no shooting settings.",
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp),
            )
            Spacer(Modifier.height(20.dp))
            StatusPanel(notice)
            SectionLabel("Set up", modifier = Modifier.padding(start = 4.dp, top = 26.dp, bottom = 8.dp))
            Column(modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(PanelLow)) {
                Steps.forEachIndexed { index, text -> StepRow(index + 1, text, last = index == Steps.lastIndex) }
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

/** The camera image faded in on the right, like the Profile camera card, with the status text over it. */
@Composable
private fun StatusPanel(notice: MonitorNotice) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow),
    ) {
        // matchParentSize so the oversized hero image never sets the panel's height.
        notice.model?.let { model -> Box(modifier = Modifier.matchParentSize()) { CameraHeroImage(model) } }
        Column(modifier = Modifier.padding(18.dp).padding(end = if (notice.model != null) 96.dp else 0.dp)) {
            Text(
                notice.title,
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                color = TextPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(notice.body, fontFamily = SansFamily, fontSize = 13.sp, lineHeight = 19.sp, color = TextMuted)
            notice.detail.forEach { line ->
                Text(line, fontFamily = MonoFamily, fontSize = 12.sp, lineHeight = 17.sp, color = TextDim, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun StepRow(number: Int, text: String, last: Boolean) {
    Column {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(number.toString(), fontFamily = MonoFamily, fontSize = 13.sp, color = Gold, modifier = Modifier.width(24.dp))
            Text(text, fontFamily = SansFamily, fontSize = 14.sp, lineHeight = 20.sp, color = TextPrimary)
        }
        if (!last) Box(modifier = Modifier.fillMaxWidth().padding(start = 40.dp).height(1.dp).background(Border))
    }
}
