package com.ilfforever.fujisync.ui.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.detail.slotRecipeName
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The last check before a recipe goes onto the camera: what [slot] holds now and what
 * it will hold after, then the gold write button. [current] is null when the camera's
 * slots haven't been read. [onConfirm] runs once the popup has slid away, then [onDismiss].
 */
@Composable
internal fun WriteConfirmSheet(
    incoming: RecipeUiModel,
    slot: String,
    current: RecipeUiModel?,
    cameraModel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var confirmed by remember { mutableStateOf(false) }
    val nowName = slotRecipeName(current?.name, slot)
        ?: if (current != null) "Unnamed recipe" else "Not read yet"

    PopupSheet(
        label = "Write to camera",
        title = "Replace $slot",
        line = if (cameraModel.isNotBlank()) "On the $cameraModel over USB-C" else "Over USB-C",
        onDismiss = {
            if (confirmed) onConfirm()
            onDismiss()
        },
    ) { sheet ->
        Column(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PanelLow)
                .padding(4.dp),
        ) {
            SlotChangeRow(tag = "Now", name = nowName, sim = current?.sim, strong = false)
            Box(Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(1.dp).background(Border))
            SlotChangeRow(
                tag = "After",
                name = incoming.name.trim().ifEmpty { "Untitled recipe" },
                sim = incoming.sim,
                strong = true,
            )
        }
        Text(
            text = "Keep the cable in until the camera confirms it.",
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp),
        )
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(
            label = "Write to $slot",
            onClick = {
                if (!confirmed) {
                    confirmed = true
                    FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
                    sheet.dismiss(playHaptic = false)
                }
            },
        )
    }
}

@Composable
private fun SlotChangeRow(tag: String, name: String, sim: String?, strong: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = tag,
            fontFamily = SansFamily,
            fontSize = 12.sp,
            color = TextDim,
            modifier = Modifier.width(40.dp),
        )
        Text(
            text = name,
            fontFamily = SansFamily,
            fontSize = 15.sp,
            color = if (strong) TextPrimary else TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (!sim.isNullOrBlank()) {
            Text(text = sim, fontFamily = SansFamily, fontSize = 12.sp, color = TextDim, maxLines = 1)
        }
    }
}
