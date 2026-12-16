package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.camera.slotsLeftAlone
import com.ilfforever.fujisync.ui.camera.slotsNotOn
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * One line above the restore button saying what the restore will change, so the person
 * knows before restoring which slots are replaced, skipped or left alone.
 */
@Composable
internal fun RestoreFitNote(
    setSlots: List<RecipeUiModel>,
    cameraSlots: List<CameraSlot>,
    modifier: Modifier = Modifier,
) {
    if (setSlots.isEmpty()) return
    val skipped = setSlots.slotsNotOn(cameraSlots)
    val leftAlone = setSlots.slotsLeftAlone(cameraSlots)
    val text = when {
        skipped.isNotEmpty() ->
            "This camera has ${spanOf(cameraSlots.map { it.label })}, so ${spanOf(skipped)} from this set won't be written."
        leftAlone.isNotEmpty() ->
            "This set only fills ${spanOf(setSlots.map { it.slot })}. The camera's ${spanOf(leftAlone)} stay as they are."
        else -> "This replaces ${spanOf(setSlots.map { it.slot })} on the camera."
    }
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextMuted,
        modifier = modifier.padding(horizontal = 4.dp),
    )
}

/** "C5 to C7" for a run of slots, "C5" for one. Slot lists here are always contiguous. */
private fun spanOf(labels: List<String>): String =
    if (labels.size <= 1) labels.firstOrNull().orEmpty() else "${labels.first()} to ${labels.last()}"
