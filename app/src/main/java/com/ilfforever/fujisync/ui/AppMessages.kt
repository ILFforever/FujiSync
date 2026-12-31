package com.ilfforever.fujisync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.camera.SlotWriteStage
import com.ilfforever.fujisync.ui.components.BottomNotice
import com.ilfforever.fujisync.ui.detail.components.WriteProblemPanel
import com.ilfforever.fujisync.ui.theme.BorderStrong
import com.ilfforever.fujisync.ui.theme.PanelHigh

/**
 * The one message at the bottom of the app, most important first. A write normally shows its result
 * on the recipe page's own button; it only comes here when that page was closed before it finished.
 */
@Composable
internal fun AppMessages(
    state: FujiSyncUiState,
    onRetryWrite: () -> Unit,
    onDismissWrite: () -> Unit,
    onCameraErrorClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val write = state.slotWrite?.takeUnless { it.isFrom(state.detailRecipe) }
    val cameraError = state.camera.visibleError()
    val toast = state.toastMessage
    when {
        write?.stage is SlotWriteStage.Refused || write?.stage is SlotWriteStage.Failed -> WriteProblemPanel(
            write = write,
            onRetry = onRetryWrite,
            onDismiss = onDismissWrite,
            modifier = modifier
                .widthIn(max = 480.dp)
                .background(PanelHigh, PanelShape)
                .border(1.dp, BorderStrong, PanelShape),
        )
        cameraError != null -> BottomNotice(text = cameraError, ok = false, onClose = onCameraErrorClose, modifier = modifier)
        write?.stage == SlotWriteStage.Written -> BottomNotice(text = "Written to ${write.slot}", ok = true, modifier = modifier)
        toast != null -> BottomNotice(text = toast, ok = !state.toastFailed, modifier = modifier)
    }
}

/**
 * Camera errors while a camera is connected. The connect page shows them itself when there is no
 * camera, and a running read or write has a panel that would cover them.
 */
private fun CameraUiState.visibleError(): String? =
    scanError.takeIf { connected && !readingSlots && !restoringSlots && !rearrangingSlots && !backingUpSlots }

private val PanelShape = RoundedCornerShape(28.dp)
