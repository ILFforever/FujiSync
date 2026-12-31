package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.camera.slotNames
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
            "This camera has ${slotNames(cameraSlots.map { it.label })}, so ${slotNames(skipped)} from this set won't be written."
        leftAlone.isNotEmpty() ->
            "This replaces ${slotNames(setSlots.map { it.slot })}. ${slotNames(leftAlone)} ${if (leftAlone.size == 1) "stays as it is" else "stay as they are"} on the camera."
        else -> "This replaces ${slotNames(setSlots.map { it.slot })} on the camera."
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
