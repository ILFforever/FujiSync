package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** One help topic: a title and how many tips it holds, plus the tips themselves. */
internal data class TroubleshootTopic(val title: String, val tips: List<Pair<String, String>>)

/** A short row that opens to show its tips as small tiles. The caller keeps one open at a time. */
@Composable
internal fun TroubleshootTopicRow(
    topic: TroubleshootTopic,
    open: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val turn by animateFloatAsState(if (open) 90f else 0f, label = "topic-chevron")
    val chevron by animateColorAsState(if (open) Gold else TextDim, label = "topic-chevron-tint")
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button, onClick = onToggle)
                .semantics { stateDescription = if (open) "Open" else "Closed" }
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = topic.title,
                fontFamily = SansFamily,
                fontSize = 15.sp,
                color = if (open) TextPrimary else TextMuted,
                modifier = Modifier.weight(1f),
            )
            Text(text = "${topic.tips.size}", fontFamily = SansFamily, fontSize = 12.sp, color = TextDim)
            Icon(
                imageVector = IconChevronRight,
                contentDescription = null,
                tint = chevron,
                modifier = Modifier.size(16.dp).rotate(turn),
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(
                modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                topic.tips.forEach { (title, body) -> TipTile(title, body) }
            }
        }
    }
}

@Composable
private fun TipTile(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(PanelHigh)
            .padding(horizontal = 12.dp, vertical = 11.dp),
    ) {
        Text(text = title, fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, color = TextPrimary)
        Text(
            text = body,
            fontFamily = SansFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = TextMuted,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}
