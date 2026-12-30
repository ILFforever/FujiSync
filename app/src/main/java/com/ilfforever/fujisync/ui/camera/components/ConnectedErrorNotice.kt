package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.CameraUiState

/**
 * Camera errors while a camera is connected, such as a refused write. The connect page shows them
 * itself when there is no camera. Waits for a running read or write, whose panel would cover it.
 */
@Composable
internal fun ConnectedErrorNotice(camera: CameraUiState, onFaded: () -> Unit, modifier: Modifier = Modifier) {
    val message = camera.scanError ?: return
    val busy = camera.readingSlots || camera.restoringSlots || camera.rearrangingSlots || camera.backingUpSlots
    if (!camera.connected || busy) return
    Box(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        ScanErrorNotice(message = message, onFaded = onFaded, visibleMs = CONNECTED_VISIBLE_MS)
    }
}

/** Longer than on the connect page: it names settings, and the user is looking elsewhere. */
private const val CONNECTED_VISIBLE_MS = 9000L
