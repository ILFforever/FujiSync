package com.ilfforever.fujisync.ui.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.capability.CameraCapability
import com.ilfforever.fujisync.ui.camera.SlotWriteStage
import com.ilfforever.fujisync.ui.camera.SlotWriteState
import com.ilfforever.fujisync.ui.components.CompatibilityNotice
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.blockingFilmSimulation
import com.ilfforever.fujisync.ui.model.compatibilitySummary
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim

/** The bottom of the recipe page: anything worth knowing before a write, the button, and its result. */
@Composable
internal fun RecipeWriteBar(
    recipe: RecipeUiModel,
    connected: Boolean,
    cameraModel: String,
    capability: CameraCapability,
    /** A library recipe has no slot yet, so its button opens the slot picker. */
    isLibraryRecipe: Boolean,
    writeBusy: Boolean,
    interactionsEnabled: Boolean,
    /** This page's own write, or null when none is running or waiting to be seen. */
    write: SlotWriteState?,
    onClick: () -> Unit,
    onRetry: () -> Unit,
    onDismissResult: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    LaunchedEffect(write?.stage) {
        when (write?.stage) {
            SlotWriteStage.Written -> FujiHaptics.perform(context, view, FujiHapticEffect.CameraWriteSuccess)
            is SlotWriteStage.Refused, is SlotWriteStage.Failed ->
                FujiHaptics.perform(context, view, FujiHapticEffect.CameraWriteFailure)
            else -> Unit
        }
    }
    // A film simulation this body does not have stops the flow here rather than at the write:
    // there is no slot worth picking, so the sheet never opens.
    val blockedSim = remember(recipe, capability, connected) {
        if (connected) blockingFilmSimulation(recipe, capability) else null
    }

    // This page's own write animates the button, which keeps its look while it closes.
    val otherWrite = writeBusy && write == null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Bg)
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 10.dp),
    ) {
        // Sits directly above the write button, where it can still change the decision. Library
        // recipes get it on the sync sheet instead, where the slot is chosen.
        val compatibility = remember(recipe, capability, cameraModel) {
            compatibilitySummary(recipe, capability, cameraModel)
        }
        if (connected && !isLibraryRecipe && !compatibility.isEmpty) {
            CompatibilityNotice(summary = compatibility)
            Spacer(Modifier.height(12.dp))
        }
        WriteButton(
            label = when {
                blockedSim != null -> "Film sim not supported"
                otherWrite -> "Writing…"
                isLibraryRecipe && !connected -> "Connect a camera to sync"
                isLibraryRecipe -> "Sync to camera"
                connected -> "Write to ${recipe.slot.ifEmpty { "C1" }}"
                else -> "Save to library"
            },
            enabled = blockedSim == null && interactionsEnabled && !otherWrite &&
                (connected || (!isLibraryRecipe && recipe.slot.isEmpty())),
            write = write,
            onClick = onClick,
            onRetry = onRetry,
            onDismiss = onDismissResult,
        )
        WriteCaption(write = write, connected = connected, cameraModel = cameraModel)
    }
}

/** The line under the button. It carries the words while the button is only a circle. */
@Composable
private fun WriteCaption(write: SlotWriteState?, connected: Boolean, cameraModel: String) {
    val written = write?.stage == SlotWriteStage.Written
    Text(
        text = when {
            written -> "Written to ${write?.slot}"
            write?.stage == SlotWriteStage.Writing -> "Writing to ${write.slot}. Keep the cable in."
            connected -> "${cameraModel.ifEmpty { "Camera" }} connected"
            else -> "No camera connected"
        },
        fontFamily = SansFamily,
        fontSize = if (written) 14.sp else 12.sp,
        lineHeight = 18.sp,
        fontWeight = if (written) FontWeight.SemiBold else FontWeight.Normal,
        color = if (written) Gold else TextDim,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}
