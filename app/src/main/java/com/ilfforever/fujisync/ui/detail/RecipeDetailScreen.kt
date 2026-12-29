package com.ilfforever.fujisync.ui.detail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.capability.CameraCapability
import com.ilfforever.fujisync.ui.components.CompatibilityNotice
import com.ilfforever.fujisync.ui.components.DeleteConfirmDialog
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.detail.components.RecipeDetailHeader
import com.ilfforever.fujisync.ui.detail.components.RecipeDetailHero
import com.ilfforever.fujisync.ui.detail.components.RecipeDetailSections
import com.ilfforever.fujisync.ui.detail.components.WriteConfirmSheet
import com.ilfforever.fujisync.ui.model.blockingFilmSimulation
import com.ilfforever.fujisync.ui.model.compatibilitySummary
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeDetailScreen(
    recipe: RecipeUiModel?,
    connected: Boolean,
    onClose: () -> Unit,
    onWrite: () -> Unit,
    onAddReferenceImage: (RecipeUiModel) -> Unit,
    onRemoveReferenceImage: (RecipeUiModel, String) -> Unit,
    onReorderReferenceImages: (RecipeUiModel, Int, Int) -> Unit = { _, _, _ -> },
    onToggleFavorite: (RecipeUiModel) -> Unit,
    onEdit: (RecipeUiModel) -> Unit,
    onClone: (RecipeUiModel) -> Unit,
    onDelete: (RecipeUiModel) -> Unit,
    writeBusy: Boolean,
    cameraModel: String = "",
    cameraName: String = "",
    cameraFirmware: String = "",
    cameraBattery: String = "",
    cameraSlots: List<RecipeUiModel> = emptyList(),
    onWriteToSlot: ((String) -> Unit)? = null,
    interactionsEnabled: Boolean = true,
    showReferenceImageBlur: Boolean = true,
    maxReferenceImages: Int = 20,
    /** True when drawn in a tablet's detail pane: no Close, and no pull-down to dismiss. */
    inPane: Boolean = false,
    /** What the attached body accepts, for the pre-write compatibility notice. */
    capability: CameraCapability = CameraCapability.Unknown,
) {
    var expandedImageIndex by remember { mutableStateOf<Int?>(null) }
    var pendingDelete by remember { mutableStateOf(false) }
    var pendingConfirmWrite by remember { mutableStateOf(false) }
    var slotPickerOpen by remember { mutableStateOf(false) }
    var qrRecipe by remember { mutableStateOf<RecipeUiModel?>(null) }
    var pullDistance by remember { mutableStateOf(0f) }
    var displayedRecipe by remember { mutableStateOf<RecipeUiModel?>(null) }
    val scrollState = rememberScrollState()

    val focusManager = LocalFocusManager.current
    LaunchedEffect(recipe) {
        if (recipe != null) {
            displayedRecipe = recipe
            pullDistance = 0f
            focusManager.clearFocus()
        }
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                // If user pulls down and we are at the top, consume the delta to track pull distance
                if (!inPane && available.y > 0 && scrollState.value == 0) {
                    pullDistance += available.y
                    return available
                }
                // If user pushes up while we have pull distance, reduce it
                if (available.y < 0 && pullDistance > 0) {
                    val consumed = available.y.coerceAtLeast(-pullDistance)
                    pullDistance += consumed
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullDistance > 400f) { // Threshold to close
                    onClose()
                    return Velocity.Zero
                }
                pullDistance = 0f
                return Velocity.Zero
            }
            
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (available.y < 0 && pullDistance > 0) {
                   pullDistance = 0f
                }
                return super.onPostScroll(consumed, available, source)
            }
        }
    }

    AnimatedVisibility(
        visible = recipe != null,
        enter = slideInVertically(initialOffsetY = { it / 3 }, animationSpec = tween(300)) + fadeIn(tween(200)),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(250)) + fadeOut(tween(150)),
    ) {
        val visibleRecipe = displayedRecipe ?: return@AnimatedVisibility
        val context = LocalContext.current
        val view = LocalView.current
        fun haptic() = FujiHaptics.perform(context, view, FujiHapticEffect.SoftConfirm)

        BackHandler(enabled = interactionsEnabled, onBack = onClose)

        LaunchedEffect(interactionsEnabled) {
            if (!interactionsEnabled) {
                pendingDelete = false
                pendingConfirmWrite = false
                slotPickerOpen = false
                qrRecipe = null
                expandedImageIndex = null
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Bg)
                .nestedScroll(nestedScrollConnection),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .graphicsLayer { translationY = pullDistance }
            ) {
                RecipeDetailHeader(
                    favorite = visibleRecipe.favorite,
                    interactionsEnabled = interactionsEnabled,
                    onClose = onClose,
                    showClose = !inPane,
                    onToggleFavorite = { haptic(); onToggleFavorite(visibleRecipe) },
                    onEdit = { haptic(); onEdit(visibleRecipe) },
                    onClone = { haptic(); onClone(visibleRecipe) },
                    onShowQr = { haptic(); qrRecipe = visibleRecipe },
                    onDelete = { pendingDelete = true },
                )

                // Scrollable content
                Box(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                ) {
                    RecipeDetailHero(
                        recipe = visibleRecipe,
                        interactionsEnabled = interactionsEnabled,
                        onExpandImage = { index -> expandedImageIndex = index },
                        onAddPhoto = { onAddReferenceImage(visibleRecipe) },
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                    RecipeDetailSections(
                        recipe = visibleRecipe,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                    Spacer(Modifier.height(120.dp))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Bg))
                        ),
                )
                } // Box

                // Sticky CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Bg)
                        .padding(horizontal = 16.dp)
                        .padding(top = 4.dp, bottom = 10.dp),
                ) {
                    // Sits directly above the write button, where it can still change the decision.
                    val compatibility = remember(visibleRecipe, capability, cameraModel) {
                        compatibilitySummary(visibleRecipe, capability, cameraModel)
                    }
                    val isLibraryRecipe = visibleRecipe.slot.isEmpty() && onWriteToSlot != null
                    // Library recipes get this on the sync sheet, where the slot is chosen. Showing
                    // it in both places would say the same thing twice on the way to one write.
                    if (connected && !isLibraryRecipe && !compatibility.isEmpty) {
                        CompatibilityNotice(summary = compatibility)
                        Spacer(Modifier.height(12.dp))
                    }
                    // A film simulation this body does not have stops the flow here rather than at
                    // the write: there is no slot worth picking, so the sheet never opens.
                    val blockedSim = if (connected) {
                        remember(visibleRecipe, capability) {
                            blockingFilmSimulation(visibleRecipe, capability)
                        }
                    } else {
                        null
                    }
                    val ctaLabel = when {
                        writeBusy -> "Writing…"
                        blockedSim != null -> "Film sim not supported"
                        isLibraryRecipe && !connected -> "Connect a camera to sync"
                        isLibraryRecipe -> "Sync to camera"
                        connected -> "Write to ${visibleRecipe.slot.ifEmpty { "C1" }}"
                        else -> "Save to library"
                    }
                    PrimaryCTA(
                        label = ctaLabel,
                        onClick = if (isLibraryRecipe) { { slotPickerOpen = true } } else { { pendingConfirmWrite = true } },
                        busy = writeBusy,
                        enabled = blockedSim == null && interactionsEnabled &&
                            if (isLibraryRecipe) (connected && !writeBusy) else (connected || visibleRecipe.slot.isEmpty()),
                    )
                    Text(
                        text = if (connected) "${cameraModel.ifEmpty { "Camera" }} connected" else "No camera connected",
                        fontFamily = SansFamily,
                        fontSize = 12.sp,
                        color = TextDim,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            }

            if (slotPickerOpen && onWriteToSlot != null) {
                SyncToCameraSheet(
                    connected = connected,
                    cameraModel = cameraModel,
                    cameraSlots = cameraSlots,
                    recipe = visibleRecipe,
                    writeBusy = writeBusy,
                    onDismiss = { slotPickerOpen = false },
                    onWriteToSlot = { slot ->
                        slotPickerOpen = false
                        onWriteToSlot(slot)
                    },
                    capability = capability,
                    cameraFirmware = cameraFirmware,
                    cameraBattery = cameraBattery,
                )
            }

            if (pendingConfirmWrite) {
                WriteConfirmSheet(
                    incoming = visibleRecipe,
                    slot = visibleRecipe.slot,
                    current = cameraSlots.firstOrNull { it.slot == visibleRecipe.slot },
                    cameraModel = cameraModel,
                    onConfirm = onWrite,
                    onDismiss = { pendingConfirmWrite = false },
                )
            }

            // Fullscreen image lightbox
            expandedImageIndex?.let { startIndex ->
                ReferenceImageLightbox(
                    imageUris = visibleRecipe.referenceImageUris,
                    startIndex = startIndex,
                    blurEnabled = showReferenceImageBlur,
                    onDismiss = { expandedImageIndex = null },
                )
            }

            qrRecipe?.let { recipeForQr ->
                RecipeQrSheet(
                    recipe = recipeForQr,
                    onDismiss = { qrRecipe = null },
                )
            }

            if (pendingDelete) {
                DeleteConfirmDialog(
                    eyebrow = "Delete recipe",
                    title = visibleRecipe.name,
                    body = "It comes off this phone for good. Any camera slot it was written to keeps it.",
                    confirmLabel = "Delete recipe",
                    onConfirm = { onDelete(visibleRecipe) },
                    onDismiss = { pendingDelete = false },
                )
            }
        }
    }
}
