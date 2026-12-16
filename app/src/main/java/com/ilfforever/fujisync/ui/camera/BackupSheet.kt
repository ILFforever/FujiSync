package com.ilfforever.fujisync.ui.camera

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.domain.model.slotRangeLabel
import com.ilfforever.fujisync.ui.camera.components.BackupReadTiles
import com.ilfforever.fujisync.ui.camera.components.SetNameField
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Reads every slot from the connected camera and keeps them on the phone as one named set. */
@Composable
fun BackupSheet(
    /** Slots on the connected body; a backup reads exactly these. */
    slotCount: Int,
    saving: Boolean = false,
    savingSlotIndex: Int = -1,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val slotRange = slotRangeLabel(slotCount)
    val defaultLabel = remember(slotRange) {
        "$slotRange · " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
    }
    var label by remember { mutableStateOf(defaultLabel) }
    var submitted by remember { mutableStateOf(false) }
    var observedSaving by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val view = LocalView.current

    PopupSheet(
        label = "Back up sets",
        title = if (saving) label.trim().ifBlank { defaultLabel } else slotRangeLabel(slotCount, " to "),
        line = "From the camera over USB-C",
        onDismiss = onDismiss,
        dismissible = !saving,
    ) { sheet ->
        fun save() {
            if (saving) return
            submitted = true
            onConfirm(label.trim().ifBlank { defaultLabel })
        }

        LaunchedEffect(saving, submitted) {
            if (saving) {
                observedSaving = true
                FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
            }
            if (submitted && observedSaving && !saving) sheet.dismiss(playHaptic = false)
        }

        AnimatedVisibility(visible = !saving) {
            SetNameField(
                caption = "Name this set",
                value = label,
                onValueChange = { label = it },
                onDone = ::save,
                hint = "FujiSync reads each slot from the camera, then keeps them together on this phone as one set.",
                modifier = Modifier.padding(top = 20.dp),
            )
        }
        AnimatedVisibility(visible = saving) {
            Column(modifier = Modifier.padding(top = 20.dp)) {
                BackupReadTiles(slotCount = slotCount, currentSlotIndex = savingSlotIndex)
                Text(
                    text = "Keep the cable in until every slot is read.",
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 14.dp),
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(
            label = if (saving) "Reading camera" else "Save set",
            busy = saving,
            enabled = !saving,
            onClick = ::save,
        )
    }
}
