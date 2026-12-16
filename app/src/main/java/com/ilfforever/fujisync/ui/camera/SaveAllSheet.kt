package com.ilfforever.fujisync.ui.camera

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.domain.model.slotRangeLabel
import com.ilfforever.fujisync.ui.camera.components.SlotSummaryPanel
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/** Copies every loaded camera slot into the phone library. The report follows in [SaveAllReportSheet]. */
@Composable
fun SaveAllSheet(
    slots: List<RecipeUiModel>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    PopupSheet(
        label = "Save to library",
        onDismiss = onDismiss,
        title = if (slots.size == 1) "1 recipe" else "${slots.size} recipes",
        line = "From ${slotRangeLabel(slots.size, " to ")} on the camera",
    ) { sheet ->
        Spacer(Modifier.height(16.dp))
        SlotSummaryPanel(slots = slots, rowHeight = 44.dp)
        Text(
            text = "Recipes already in your library are skipped.",
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 16.dp),
        )
        PrimaryCTA(
            label = "Save all to library",
            onClick = {
                FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
                onConfirm()
                sheet.dismiss(playHaptic = false)
            },
        )
    }
}
