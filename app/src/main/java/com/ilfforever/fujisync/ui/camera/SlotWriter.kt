package com.ilfforever.fujisync.ui.camera

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.ilfforever.fujisync.R
import com.ilfforever.fujisync.data.usb.CameraSessionManager
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.domain.model.CameraSlot
import com.ilfforever.fujisync.domain.model.customSlotsFor
import com.ilfforever.fujisync.domain.model.slotRangeLabel
import com.ilfforever.fujisync.domain.repository.CameraRepository
import com.ilfforever.fujisync.ui.CameraUiState
import com.ilfforever.fujisync.ui.UiTimings
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Writes one recipe to one slot and keeps the outcome in [write] for the page to show. A good write
 * clears itself after a moment. A refusal or failure stays until [dismiss] or [retry].
 */
internal class SlotWriter(
    private val appContext: Context,
    private val usbManager: UsbManager,
    private val repository: CameraRepository,
    private val sessionManager: CameraSessionManager,
    private val scope: CoroutineScope,
    private val camera: MutableStateFlow<CameraUiState>,
    private val busy: MutableStateFlow<Boolean>,
    private val requestPermission: (UsbDevice) -> Unit,
) {
    private val _write = MutableStateFlow<SlotWriteState?>(null)
    val write: StateFlow<SlotWriteState?> = _write.asStateFlow()

    fun start(recipe: RecipeUiModel, slotLabel: String) {
        if (busy.value) return
        val writing = SlotWriteState(slot = slotLabel, recipe = recipe)
        val selected = repository.scanUsb().firstOrNull { it.mode == CameraUsbMode.Ptp }
        if (selected == null || !camera.value.connected) {
            _write.value = writing.failed(appContext.getString(R.string.error_camera_disconnected))
            return
        }
        if (!usbManager.hasPermission(selected.device)) {
            _write.value = null
            requestPermission(selected.device)
            return
        }
        val slots = customSlotsFor(camera.value.cameraModel)
        val slot = slots.firstOrNull { it.label == slotLabel }
        if (slot == null) {
            _write.value = writing.failed(
                appContext.getString(R.string.error_slot_not_on_camera, slotLabel, slotRangeLabel(slots.size)),
            )
            return
        }

        busy.value = true
        _write.value = writing
        scope.launch {
            val report = sessionManager.withSession(selected.device, camera.value.writeDelayMs, camera.value.capability) { body, _ ->
                body.writeAndReport(slot, recipe.copy(libraryId = null))
            }
            busy.value = false
            val done = report.fold(
                onSuccess = { writing.copy(stage = it.result) },
                onFailure = { writing.failed(it.message ?: appContext.getString(R.string.error_write_failed)) },
            )
            report.getOrNull()?.inSlot?.let { now ->
                camera.update { it.copy(slots = it.slots.replaceSlot(slot, now)) }
            }
            _write.value = done
            if (done.stage == SlotWriteStage.Written) {
                delay(UiTimings.TOAST_DISMISS_MS)
                _write.compareAndSet(done, null)
            }
        }
    }

    fun retry() {
        val last = _write.value ?: return
        start(last.recipe, last.slot)
    }

    /** Leaves a running write alone: its result still has to be shown. */
    fun dismiss() {
        _write.update { if (it?.stage == SlotWriteStage.Writing) it else null }
    }

    private fun SlotWriteState.failed(reason: String) = copy(stage = SlotWriteStage.Failed(reason))

    private fun List<RecipeUiModel>.replaceSlot(slot: CameraSlot, recipe: RecipeUiModel): List<RecipeUiModel> =
        if (any { it.slot == slot.label }) map { if (it.slot == slot.label) recipe else it } else this + recipe
}
