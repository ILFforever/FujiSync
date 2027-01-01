package com.ilfforever.fujisync.ui.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.camera.RefusedSetting
import com.ilfforever.fujisync.ui.camera.SlotWriteStage
import com.ilfforever.fujisync.ui.camera.SlotWriteState
import com.ilfforever.fujisync.ui.components.StatusMark
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * What went wrong with a write, and what the camera kept for each refused setting. It has no
 * background of its own: [WriteButton] grows into it.
 */
@Composable
internal fun WriteProblemPanel(
    write: SlotWriteState?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keeps the last problem on screen while the panel closes, when the write is already gone.
    var shown by remember { mutableStateOf(write) }
    if (write?.stage is SlotWriteStage.Refused || write?.stage is SlotWriteStage.Failed) shown = write
    val problem = shown ?: return
    val refused = (problem.stage as? SlotWriteStage.Refused)?.settings.orEmpty()

    Column(
        modifier = modifier
            .padding(start = 14.dp, end = 14.dp, top = 24.dp, bottom = 14.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StatusMark(ok = false, size = 56.dp)
        Text(
            text = if (refused.isEmpty()) "Couldn't write to ${problem.slot}" else "${problem.slot} isn't complete",
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 14.dp),
        )
        Text(
            text = when (val stage = problem.stage) {
                is SlotWriteStage.Failed -> stage.reason
                else -> "The camera refused ${refused.size} ${if (refused.size == 1) "setting" else "settings"}"
            },
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp),
        )
        if (refused.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .padding(start = 4.dp, end = 4.dp, top = 16.dp)
                    .heightIn(max = LIST_MAX_HEIGHT)
                    .verticalScroll(rememberScrollState()),
            ) {
                refused.forEach { RefusedRow(it) }
            }
        }
        (problem.stage as? SlotWriteStage.Refused)?.advice?.let { Advice(it) }
        Spacer(Modifier.height(if (refused.isEmpty()) 20.dp else 8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResultButton("Close", background = BorderStrong, color = TextPrimary, onClick = onDismiss)
            ResultButton("Try again", background = Gold, color = Bg, onClick = onRetry)
        }
    }
}

@Composable
private fun Advice(text: String) {
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextPrimary,
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 10.dp),
    )
}

@Composable
private fun RefusedRow(setting: RefusedSetting) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(BorderStrong))
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = setting.label,
            fontFamily = SansFamily,
            fontSize = 15.sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = setting.kept?.let { "stays $it" } ?: "not changed",
            fontFamily = SansFamily,
            fontSize = 15.sp,
            color = TextMuted,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun RowScope.ResultButton(label: String, background: Color, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(background)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = color)
    }
}

/** Five and a half settings: the cut row shows that a longer list scrolls. */
private val LIST_MAX_HEIGHT = 258.dp
