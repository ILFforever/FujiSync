package com.ilfforever.fujisync.ui.shots.components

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
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val Steps = listOf(
    "On the camera, set USB mode to USB TETHER SHOOTING AUTO.",
    "Use a USB-C cable that carries data, not one made only for charging.",
    "Plug the camera into the phone and shoot as usual. Each shot lands here.",
)

/** Shown before shots can come in: an intro, the status panel and the three setup steps. */
@Composable
internal fun ShotsSetupGuide(
    notice: ShotsNotice,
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
                text = "Shoot on the camera and each new shot is copied to the phone as you take it, into Pictures/FujiSync. Files already on the card stay where they are, and FujiSync changes no camera settings.",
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

/** The camera image faded in on the right, like the Monitor page, with the status text over it. */
@Composable
private fun StatusPanel(notice: ShotsNotice) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow),
    ) {
        notice.model?.let { model -> Box(modifier = Modifier.matchParentSize()) { CameraHeroImage(model) } }
        Column(modifier = Modifier.padding(18.dp).padding(end = if (notice.model != null) 96.dp else 0.dp)) {
            Text(notice.title, fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 22.sp, color = TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(notice.body, fontFamily = SansFamily, fontSize = 13.sp, lineHeight = 19.sp, color = TextMuted)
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
