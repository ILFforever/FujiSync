package com.ilfforever.fujisync.ui.smartref

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import com.ilfforever.fujisync.ui.components.ReadingScreen
import com.ilfforever.fujisync.ui.smartref.components.SmartRefBatchSheet

/** Draws whichever step the batch is on, over the whole app. Nothing while it is idle. */
@Composable
fun SmartRefBatchOverlay(
    state: SmartRefBatchUiState,
    onToggle: (SmartRefPhoto) -> Unit,
    onAdd: () -> Unit,
    onClose: () -> Unit,
) {
    when (state) {
        SmartRefBatchUiState.Idle -> Unit
        is SmartRefBatchUiState.Reading -> {
            BackHandler(onBack = onClose)
            ReadingScreen("Smart reference", "Reading ${state.current} of ${state.total}", "Matching them to your library.")
        }
        is SmartRefBatchUiState.Review, is SmartRefBatchUiState.Done ->
            SmartRefBatchSheet(state = state, onToggle = onToggle, onAdd = onAdd, onClose = onClose)
    }
}
