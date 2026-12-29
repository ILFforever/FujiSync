package com.ilfforever.fujisync.ui.camera

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.Danger
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Reads the camera back after a write and shows each slot as it lands, flagging any
 * slot that doesn't match what was sent.
 *
 * [standalone] is true when the caller gives no frame of its own (the slot order sheet):
 * this then scrolls and pads itself. Inside a popup frame it does neither.
 */
@Composable
internal fun RestoreReadingContent(
    /** Rows to show: the connected body's slot count. */
    slotCount: Int,
    readingSlotIndex: Int,
    loadedSlots: List<RecipeUiModel>,
    expectedSlots: List<RecipeUiModel>? = null,
    readingSlots: Boolean,
    onClose: () -> Unit,
    standalone: Boolean = true,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var wasReading by remember { mutableStateOf(readingSlots) }
    LaunchedEffect(readingSlots) {
        if (wasReading && !readingSlots) {
            FujiHaptics.perform(context, view, FujiHapticEffect.SuccessPause)
        }
        wasReading = readingSlots
    }
    val pulse by rememberInfiniteTransition(label = "restore-read").animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "restore-read-pulse",
    )
    val mismatches = (0 until slotCount).count { idx ->
        slotMismatch(loadedSlots.getOrNull(idx), expectedSlots?.getOrNull(idx))
    }
    val frame = if (standalone) {
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(top = 18.dp, bottom = 10.dp)
    } else {
        Modifier.padding(top = 2.dp)
    }

    Column(modifier = Modifier.fillMaxWidth().then(frame)) {
        SectionLabel(text = if (readingSlots) "Checking the camera" else "Camera checked")
        Text(
            text = when {
                readingSlots -> "Reading each slot back"
                mismatches > 0 -> "$mismatches slot${if (mismatches == 1) "" else "s"} didn't match"
                else -> "Every slot matches"
            },
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            color = TextPrimary,
            modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PanelLow)
                .padding(4.dp),
        ) {
            repeat(slotCount) { idx ->
                ReadingRow(
                    slotLabel = "C${idx + 1}",
                    loaded = loadedSlots.getOrNull(idx),
                    mismatch = slotMismatch(loadedSlots.getOrNull(idx), expectedSlots?.getOrNull(idx)),
                    active = idx == readingSlotIndex,
                    pulse = pulse,
                )
            }
        }
        if (mismatches > 0 && !readingSlots) {
            Text(
                text = "Write those slots again, or check the camera's menu.",
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp),
            )
        }
        Box(Modifier.height(16.dp))
        PrimaryCTA(label = "Close", enabled = !readingSlots, onClick = onClose)
    }
}

private fun slotMismatch(loaded: RecipeUiModel?, expected: RecipeUiModel?): Boolean =
    loaded != null && expected != null &&
        loaded.copy(slot = "", libraryId = null) != expected.copy(slot = "", libraryId = null)

@Composable
private fun ReadingRow(
    slotLabel: String,
    loaded: RecipeUiModel?,
    mismatch: Boolean,
    active: Boolean,
    pulse: Float,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = slotLabel,
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = when {
                mismatch -> Danger
                loaded != null -> Gold
                active -> Gold.copy(alpha = pulse)
                else -> TextDim
            },
            modifier = Modifier.width(24.dp),
        )
        when {
            loaded != null -> {
                Text(
                    text = loaded.name,
                    fontFamily = SansFamily,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (mismatch) "Doesn't match" else loaded.sim.trimEnd('.'),
                    fontFamily = SansFamily,
                    fontSize = 12.sp,
                    color = if (mismatch) Danger else TextDim,
                    maxLines = 1,
                )
            }
            active -> Text(
                text = "Reading",
                fontFamily = SansFamily,
                fontSize = 14.sp,
                color = Gold.copy(alpha = pulse),
                modifier = Modifier.weight(1f),
            )
            else -> Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(PanelHigh),
            )
        }
    }
}
