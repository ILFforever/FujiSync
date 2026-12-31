package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.domain.model.DEFAULT_CUSTOM_SLOT_COUNT
import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.SheetBg
import com.ilfforever.fujisync.ui.theme.SheetBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.ilfforever.fujisync.ui.camera.components.ComposeRecipePicker
import com.ilfforever.fujisync.ui.camera.components.ComposeSetSaved
import com.ilfforever.fujisync.ui.camera.components.ComposeSlotAssignment
import com.ilfforever.fujisync.ui.camera.components.toSlotRecipe
import androidx.compose.foundation.layout.statusBarsPadding
import com.ilfforever.fujisync.ui.adaptive.sheetPlacement
import com.ilfforever.fujisync.ui.adaptive.sheetFrame
import com.ilfforever.fujisync.ui.adaptive.shape
import com.ilfforever.fujisync.ui.adaptive.alignment
import com.ilfforever.fujisync.ui.adaptive.SheetPlacement

private sealed class ComposePhase {
    data object Assigning : ComposePhase()
    data class Picking(val slotIdx: Int) : ComposePhase()
    data class Saved(val setLabel: String) : ComposePhase()
}

/** Width of the Compose a set panel when it sits at the side on tablets. */
private val ComposePanelWidth = 420.dp

@Composable
fun ComposeSetSheet(
    libraryRecipes: List<LibraryRecipeUiModel>,
    onDismiss: () -> Unit,
    onSave: (label: String, slots: List<RecipeUiModel>) -> Unit,
    /** Recipes picked in Library; they fill C1 onward so the person only adjusts. */
    preselected: List<LibraryRecipeUiModel> = emptyList(),
    /** Slots in the set: the camera's own count (four on an X-M5), so it restores cleanly. */
    slotCount: Int = DEFAULT_CUSTOM_SLOT_COUNT,
) {
    val slotLabels = remember(slotCount) { CameraSlot.entries.take(slotCount).map { it.label } }
    val motionEnabled = ValueAnimator.areAnimatorsEnabled()
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(!motionEnabled) }
    val defaultLabel = remember {
        "Custom · " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
    }
    var label by remember { mutableStateOf(defaultLabel) }
    val assignments = remember {
        mutableStateMapOf<Int, LibraryRecipeUiModel>().apply {
            preselected.take(slotLabels.size).forEachIndexed { index, recipe -> put(index, recipe) }
        }
    }
    var phase by remember { mutableStateOf<ComposePhase>(ComposePhase.Assigning) }
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current
    val view = LocalView.current

    fun dismissWithMotion() {
        FujiHaptics.perform(context, view, FujiHapticEffect.SheetDismiss)
        if (!motionEnabled) { onDismiss(); return }
        scope.launch { visible = false; delay(180); onDismiss() }
    }

    BackHandler {
        when (val p = phase) {
            is ComposePhase.Picking -> { phase = ComposePhase.Assigning; searchQuery = "" }
            is ComposePhase.Saved -> dismissWithMotion()
            is ComposePhase.Assigning -> dismissWithMotion()
        }
    }

    LaunchedEffect(motionEnabled) {
        visible = true
        FujiHaptics.perform(context, view, FujiHapticEffect.SheetOpen)
    }

    // Tablets get a full-height panel on the right, so the library stays in view while
    // the set is built. Phones keep the bottom sheet.
    val placement = sheetPlacement(tablet = SheetPlacement.Side)
    val side = placement == SheetPlacement.Side
    val shape = placement.shape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (side) 0.45f else 0.72f))
            .imePadding()
            .clickable(onClick = ::dismissWithMotion),
        contentAlignment = placement.alignment,
    ) {
        Column(
            modifier = Modifier
                .sheetFrame(placement, sideWidth = ComposePanelWidth)
                .then(if (side) Modifier else Modifier.heightIn(max = 680.dp))
                .clip(shape)
                .background(SheetBg)
                .border(1.dp, SheetBorder, shape)
                .clickable(onClick = {})
                .then(if (side) Modifier.statusBarsPadding() else Modifier)
                .navigationBarsPadding(),
        ) {
            Spacer(Modifier.height(if (side) 8.dp else 17.dp))

            AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    when {
                        targetState is ComposePhase.Saved ->
                            (fadeIn(tween(220)) + slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 5 })
                                .togetherWith(fadeOut(tween(150)))
                        targetState is ComposePhase.Picking ->
                            (fadeIn(tween(150)) + slideInHorizontally(tween(250, easing = FastOutSlowInEasing)) { it / 4 })
                                .togetherWith(fadeOut(tween(100)) + slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { -it / 4 })
                        else ->
                            (fadeIn(tween(150)) + slideInHorizontally(tween(250, easing = FastOutSlowInEasing)) { -it / 4 })
                                .togetherWith(fadeOut(tween(100)) + slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { it / 4 })
                    }
                },
                label = "compose-phase",
            ) { p ->
                when (p) {
                    is ComposePhase.Picking -> ComposeRecipePicker(
                        slotLabel = slotLabels[p.slotIdx],
                        recipes = libraryRecipes,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        onPick = { recipe ->
                            assignments[p.slotIdx] = recipe
                            FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
                            phase = ComposePhase.Assigning
                            searchQuery = ""
                        },
                        onBack = { phase = ComposePhase.Assigning; searchQuery = "" },
                    )
                    is ComposePhase.Saved -> ComposeSetSaved(setLabel = p.setLabel, onDone = ::dismissWithMotion)
                    is ComposePhase.Assigning -> ComposeSlotAssignment(
                        label = label,
                        onLabelChange = { label = it },
                        slotLabels = slotLabels,
                        assignments = assignments,
                        onSlotTap = { idx ->
                            FujiHaptics.perform(context, view, FujiHapticEffect.SheetOpen)
                            phase = ComposePhase.Picking(idx)
                        },
                        onSlotClear = { idx ->
                            FujiHaptics.perform(context, view, FujiHapticEffect.Selection)
                            assignments.remove(idx)
                        },
                        onCancel = ::dismissWithMotion,
                        onSave = {
                            val finalLabel = label.trim().ifBlank { defaultLabel }
                            val slots = slotLabels.mapIndexedNotNull { idx, slotLabel ->
                                assignments[idx]?.toSlotRecipe(slotLabel)
                            }
                            onSave(finalLabel, slots)
                            FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
                            phase = ComposePhase.Saved(finalLabel)
                        },
                    )
                }
            }
        }
    }
}
