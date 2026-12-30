package com.ilfforever.fujisync.ui.camera

import androidx.compose.animation.AnimatedVisibility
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
import com.ilfforever.fujisync.ui.camera.components.RearrangeSlotGrid
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * Moves recipes between the camera's slots. Nothing is written until Apply; then the full-screen
 * progress takes over, and this comes back to show what the camera holds afterwards.
 */
@Composable
internal fun RearrangeRecipesSheet(
    slots: List<RecipeUiModel>,
    slotCount: Int,
    writeBusy: Boolean,
    isRearrangeValidation: Boolean,
    readingSlots: Boolean,
    readingSlotIndex: Int,
    onDismiss: () -> Unit,
    onApply: (List<RecipeUiModel>) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    // Kept from when the sheet opened: the readback replaces the slots while this is still needed.
    val original = remember { slots.take(slotCount) }
    var draft by remember { mutableStateOf(original) }

    LaunchedEffect(readingSlotIndex) {
        if (readingSlotIndex >= 0) FujiHaptics.performStepClick(context, view, step = readingSlotIndex, total = slotCount)
    }

    // While writes run only the full-screen progress shows.
    if (writeBusy && !isRearrangeValidation) return

    PopupSheet(
        label = if (isRearrangeValidation) null else "Rearrange recipes", // the check draws its own header
        title = if (isRearrangeValidation) null else slotRangeLabel(slotCount, " to "),
        line = if (isRearrangeValidation) null else "Drag a recipe onto another slot to swap them",
        onDismiss = onDismiss,
        dismissible = !(isRearrangeValidation && readingSlots),
    ) { sheet ->
        if (isRearrangeValidation) {
            RestoreReadingContent(
                slotCount = slotCount,
                readingSlotIndex = readingSlotIndex,
                loadedSlots = slots,
                expectedSlots = draft,
                readingSlots = readingSlots,
                onClose = { sheet.dismiss() },
                standalone = false,
            )
            return@PopupSheet
        }

        val changes = draft.indices.count { draft[it] != original[it] }
        RearrangeSlotGrid(
            recipes = draft,
            enabled = !writeBusy,
            onSwap = { from, to -> draft = draft.swapped(from, to) },
            modifier = Modifier.padding(top = 20.dp),
        )
        AnimatedVisibility(visible = changes > 0) {
            Text(
                text = "$changes slots will be rewritten on the camera.",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 14.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(
            label = "Apply order",
            enabled = changes > 0 && draft.size == slotCount,
            onClick = {
                FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
                onApply(draft)
            },
        )
    }
}

internal fun <T> List<T>.swapped(a: Int, b: Int): List<T> =
    if (a !in indices || b !in indices) this else toMutableList().also { it[a] = this[b]; it[b] = this[a] }
