package com.ilfforever.fujisync.ui.camera

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.camera.components.RestoreFitNote
import com.ilfforever.fujisync.ui.camera.components.RestoreSetList
import com.ilfforever.fujisync.ui.camera.components.SlotSummaryPanel
import com.ilfforever.fujisync.ui.components.DeleteConfirmDialog
import com.ilfforever.fujisync.ui.components.IconEdit
import com.ilfforever.fujisync.ui.components.IconTrash
import com.ilfforever.fujisync.ui.components.PanelButton
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.SlotBackupMeta
import com.ilfforever.fujisync.ui.model.SlotBackupSet
import com.ilfforever.fujisync.ui.theme.Danger
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

private enum class RestorePhase { Idle, Working, Validating }

/**
 * Loads a saved backup set onto the camera. One page: the saved sets, the picked set's
 * slots in view, rename and delete, then restore. After restoring, the same popup reads
 * the camera back to check every slot landed.
 */
@Composable
fun RestoreSheet(
    /** The connected body's own slots; a set only writes the ones it shares with them. */
    cameraSlots: List<CameraSlot>,
    meta: SlotBackupMeta?,
    backupSlots: List<RecipeUiModel>? = null,
    backupSets: List<SlotBackupSet> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onDelete: () -> Unit = {},
    onRename: (String) -> Unit = {},
    onSelectBackup: (String) -> Unit = {},
    restoreInProgress: Boolean = false,
    isRestoringValidation: Boolean = false,
    readingSlots: Boolean = false,
    readingSlotIndex: Int = -1,
    loadedSlots: List<RecipeUiModel> = emptyList(),
) {
    var renaming by remember { mutableStateOf(false) }
    var confirmingDelete by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf(RestorePhase.Idle) }
    var deleted by remember { mutableStateOf(false) }
    val showValidation = isRestoringValidation || phase == RestorePhase.Validating
    val selectedId = meta?.id
    val visibleSets = backupSets.ifEmpty {
        if (meta != null && backupSlots != null) listOf(SlotBackupSet(meta, backupSlots)) else emptyList()
    }
    val selectedSlots = visibleSets.firstOrNull { it.meta.id == selectedId }?.slots ?: backupSlots.orEmpty()
    val context = LocalContext.current
    val view = LocalView.current

    LaunchedEffect(readingSlotIndex) {
        if (readingSlotIndex >= 0) FujiHaptics.performStepClick(context, view, step = readingSlotIndex, total = cameraSlots.size)
    }
    // Working → Validating once the view model starts its post-restore read.
    // The check stays open until the person closes it.
    LaunchedEffect(readingSlots, restoreInProgress, isRestoringValidation) {
        if (isRestoringValidation) phase = RestorePhase.Validating
        else if (phase == RestorePhase.Working && readingSlots) phase = RestorePhase.Validating
    }

    PopupSheet(
        label = if (showValidation) null else "Restore a set",
        onDismiss = onDismiss,
        // Closing is blocked only while writes or the check read are in flight.
        dismissible = !restoreInProgress && !(showValidation && readingSlots),
    ) { sheet ->
        if (showValidation) {
            RestoreReadingContent(
                slotCount = cameraSlots.size,
                readingSlotIndex = readingSlotIndex,
                loadedSlots = loadedSlots,
                readingSlots = readingSlots,
                onClose = { sheet.dismiss() },
                standalone = false,
            )
        } else {
            Text(
                text = "Pick a set to load onto the camera",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 10.dp),
            )
            RestoreSetList(
                sets = visibleSets,
                selectedId = selectedId,
                onSelect = { id ->
                    if (id != selectedId) {
                        FujiHaptics.perform(context, view, FujiHapticEffect.Selection)
                        onSelectBackup(id)
                    }
                },
            )
            if (meta != null && selectedSlots.isNotEmpty()) {
                SectionLabel(
                    text = "In ${meta.label}",
                    modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp),
                )
                SlotSummaryPanel(slots = selectedSlots, rowHeight = 40.dp)
            }
            if (meta != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PanelButton(label = "Rename", icon = IconEdit, onClick = { renaming = true }, modifier = Modifier.weight(1f))
                    PanelButton(
                        label = "Delete",
                        icon = IconTrash,
                        iconTint = Danger,
                        onClick = {
                            FujiHaptics.perform(context, view, FujiHapticEffect.Selection)
                            confirmingDelete = true
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                RestoreFitNote(
                    setSlots = selectedSlots,
                    cameraSlots = cameraSlots,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            PrimaryCTA(
                label = "Restore set",
                enabled = meta != null,
                busy = phase == RestorePhase.Working,
                onClick = {
                    if (phase != RestorePhase.Idle) return@PrimaryCTA
                    FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
                    phase = RestorePhase.Working
                    onConfirm()
                },
            )
        }
        // Delete closes the popup once it's done.
        LaunchedEffect(deleted) { if (deleted) sheet.dismiss(playHaptic = false) }
    }

    if (confirmingDelete && meta != null) {
        DeleteConfirmDialog(
            eyebrow = "Delete set",
            title = meta.label,
            confirmLabel = "Delete set",
            body = "This set comes off this phone. The slots on the camera stay as they are.",
            onConfirm = {
                FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
                confirmingDelete = false
                onDelete()
                deleted = true
            },
            onDismiss = { confirmingDelete = false },
        )
    }

    if (renaming && meta != null) {
        RenameSheet(
            currentLabel = meta.label,
            hint = "Saved ${meta.savedAt}",
            onDismiss = { renaming = false },
            onConfirm = { newLabel ->
                if (newLabel.isNotBlank() && newLabel != meta.label) onRename(newLabel)
                renaming = false
            },
        )
    }
}
