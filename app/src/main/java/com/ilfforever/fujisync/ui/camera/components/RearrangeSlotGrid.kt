package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel

private const val COLUMNS = 4

/**
 * The Home slot grid with tiles that can be dragged. Dropping a recipe on another slot swaps the
 * two, so every other slot stays as it is and the camera has at most two slots to write per move.
 */
@Composable
internal fun RearrangeSlotGrid(
    recipes: List<RecipeUiModel>,
    enabled: Boolean,
    onSwap: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    // Where each tile rests, measured outside the drag offset so it never moves with the finger.
    val bounds = remember { mutableStateMapOf<Int, Rect>() }
    var dragging by remember { mutableIntStateOf(-1) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var target by remember { mutableIntStateOf(-1) }
    val currentOnSwap by rememberUpdatedState(onSwap)

    fun slotUnder(point: Offset): Int = bounds.entries.firstOrNull { point in it.value }?.key ?: -1

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        recipes.indices.chunked(COLUMNS).forEach { row ->
            // The row holding the dragged tile goes on top, or the tile slides under the next row.
            Row(
                modifier = Modifier.zIndex(if (dragging in row) 1f else 0f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { index ->
                    key(index) {
                        val isDragging = index == dragging
                        SlotTile(
                            slotLabel = CameraSlot.entries[index].label,
                            recipe = recipes[index],
                            highlighted = isDragging || index == target,
                            modifier = Modifier
                                .weight(1f)
                                .onGloballyPositioned { bounds[index] = it.boundsInRoot() }
                                .zIndex(if (isDragging) 1f else 0f)
                                .semantics {
                                    customActions = recipes.indices.filter { it != index }.map { other ->
                                        CustomAccessibilityAction("Swap with ${CameraSlot.entries[other].label}") {
                                            if (enabled) currentOnSwap(index, other)
                                            enabled
                                        }
                                    }
                                }
                                .pointerInput(enabled) {
                                    if (!enabled) return@pointerInput
                                    fun drop(swap: Boolean) {
                                        if (swap && target >= 0) {
                                            FujiHaptics.perform(context, view, FujiHapticEffect.SoftConfirm)
                                            currentOnSwap(index, target)
                                        }
                                        dragging = -1
                                        target = -1
                                        offset = Offset.Zero
                                    }
                                    detectDragGestures(
                                        onDragStart = {
                                            dragging = index
                                            FujiHaptics.perform(context, view, FujiHapticEffect.SoftConfirm)
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            offset += amount
                                            val centre = bounds[index]?.center ?: return@detectDragGestures
                                            val over = slotUnder(centre + offset).takeIf { it != index } ?: -1
                                            if (over != target) {
                                                target = over
                                                if (over >= 0) FujiHaptics.perform(context, view, FujiHapticEffect.SoftConfirm)
                                            }
                                        },
                                        onDragEnd = { drop(swap = true) },
                                        onDragCancel = { drop(swap = false) },
                                    )
                                }
                                .graphicsLayer {
                                    if (isDragging) {
                                        translationX = offset.x
                                        translationY = offset.y
                                        scaleX = DRAG_SCALE
                                        scaleY = DRAG_SCALE
                                        shape = SlotTileShape
                                        shadowElevation = 10.dp.toPx()
                                    }
                                },
                        )
                    }
                }
                repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private const val DRAG_SCALE = 1.06f
