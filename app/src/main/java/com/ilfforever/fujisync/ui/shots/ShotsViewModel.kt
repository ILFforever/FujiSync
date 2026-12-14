package com.ilfforever.fujisync.ui.shots

import android.content.Context
import android.graphics.Bitmap
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ilfforever.fujisync.data.tether.ShotPicture
import com.ilfforever.fujisync.data.tether.ShotWatchPhase
import com.ilfforever.fujisync.data.tether.TetherShotSession
import com.ilfforever.fujisync.data.tether.TetherShotStore
import com.ilfforever.fujisync.data.usb.CameraHeartbeat
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.usb.FujiUsbDevice
import com.ilfforever.fujisync.data.usb.UsbPtpConnection
import com.ilfforever.fujisync.data.uvc.WebcamLog
import com.ilfforever.fujisync.domain.repository.CameraRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the Tether shots page: finds a body in USB tether mode, asks Android for USB access,
 * and runs [TetherShotSession] while the page is in front. In the background the session stops,
 * so the USB lock goes back to the rest of the app.
 */
@HiltViewModel
class ShotsViewModel @Inject constructor(
    @ApplicationContext appContext: Context,
    private val usbManager: UsbManager,
    private val repository: CameraRepository,
    connectionFactory: UsbPtpConnection,
    heartbeat: CameraHeartbeat,
) : ViewModel() {

    private val session = TetherShotSession(usbManager, connectionFactory, heartbeat.usbMutex, TetherShotStore(appContext))

    private val _state = MutableStateFlow(ShotsUiState())
    val state: StateFlow<ShotsUiState> = _state.asStateFlow()

    /** Kept out of [state] so a new picture does not copy the page state. */
    val thumbnails: StateFlow<Map<Int, Bitmap>> = session.thumbnails
    val latest: StateFlow<ShotPicture?> = session.latest

    private val _usbPermissionRequests = MutableSharedFlow<UsbDevice>(extraBufferCapacity = 1)
    val usbPermissionRequests: SharedFlow<UsbDevice> = _usbPermissionRequests.asSharedFlow()

    private var foreground = false
    private var scanJob: Job? = null
    private var scannedMode = CameraUsbMode.NotPlugged
    private var scannedModel: String? = null
    private var askedUsbFor: String? = null
    private var usbPermissionDenied = false

    init {
        viewModelScope.launch { session.state.collect { publish() } }
    }

    fun onForeground() {
        foreground = true
        startScanning()
    }

    fun onBackground() {
        foreground = false
        scanJob?.cancel()
        session.stop()
        publish()
    }

    fun onUsbPermissionResult(granted: Boolean) {
        usbPermissionDenied = !granted
        if (granted && foreground) scanOnce(forceStart = true)
        publish()
    }

    /** Try again after a refused permission, a wrong mode or an error. */
    fun retry() {
        usbPermissionDenied = false
        askedUsbFor = null
        session.stop()
        scanOnce(forceStart = true)
    }

    private fun startScanning() {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            while (isActive) {
                scanOnce(forceStart = false)
                delay(SCAN_EVERY_MS)
            }
        }
    }

    private fun scanOnce(forceStart: Boolean) {
        val devices = runCatching { repository.scanUsb() }.getOrDefault(emptyList())
        scannedMode = devices.firstOrNull()?.mode ?: CameraUsbMode.NotPlugged
        scannedModel = devices.firstOrNull()?.productName
        val ptp = devices.firstOrNull { it.mode == CameraUsbMode.Ptp }
        if (ptp != null) {
            start(ptp, forceStart)
        } else {
            // Unplugged or in another mode: let the session wind down and start fresh next time.
            session.reset()
            askedUsbFor = null
        }
        publish()
    }

    private fun start(device: FujiUsbDevice, forceStart: Boolean) {
        if (!usbManager.hasPermission(device.device)) {
            if (askedUsbFor != device.deviceName && !usbPermissionDenied) {
                askedUsbFor = device.deviceName
                _usbPermissionRequests.tryEmit(device.device)
            }
            return
        }
        // A body in the wrong mode or one that failed stays put until the user tries again.
        val settled = session.state.value.phase in SETTLED
        if (session.running || (settled && !forceStart)) return
        WebcamLog.i("shots: starting on ${device.deviceName}")
        session.start(device.device, viewModelScope)
    }

    private fun publish() {
        val s = session.state.value
        _state.update {
            it.copy(
                stage = shotsStage(ShotsInputs(scannedMode, scannedModel, usbPermissionDenied, s)),
                modelName = s.modelName ?: scannedModel,
                shots = s.shots,
            )
        }
    }

    override fun onCleared() {
        session.stop()
    }

    private companion object {
        const val SCAN_EVERY_MS = 1_500L
        val SETTLED = setOf(ShotWatchPhase.NotTetherMode, ShotWatchPhase.Error)
    }
}
