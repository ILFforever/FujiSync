package com.ilfforever.fujisync.ui.dev

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ilfforever.fujisync.data.ptp.PtpConstants
import com.ilfforever.fujisync.data.ptp.parseDeviceInfo
import com.ilfforever.fujisync.data.usb.CameraHeartbeat
import com.ilfforever.fujisync.data.usb.CameraUsbMode
import com.ilfforever.fujisync.data.usb.ImageObjectSummary
import com.ilfforever.fujisync.data.usb.ImageTransferProbeResult
import com.ilfforever.fujisync.data.usb.UsbPtpConnection
import com.ilfforever.fujisync.data.usb.runImageTransferProbe
import com.ilfforever.fujisync.domain.repository.CameraRepository
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject

// Read-only bench answering: does this camera hand over stored images via standard PTP
// (GetStorageIDs -> GetObjectHandles -> GetObjectInfo -> GetThumb) while sitting in the same
// USB RAW CONV./BACKUP RESTORE session already used for recipes, or does image access need a
// different USB mode? See ImageTransferProbe.kt for the wire-level detail and why this stops at
// GetThumb rather than a full-size GetObject. Never writes anything.
@HiltViewModel
class ImageTransferProbeViewModel @Inject constructor(
    private val repository: CameraRepository,
    private val connectionFactory: UsbPtpConnection,
    private val heartbeat: CameraHeartbeat,
) : ViewModel() {

    sealed class State {
        object Idle : State()
        data class Running(val phase: String) : State()
        data class Done(val result: ImageTransferProbeResult) : State()
        data class Error(val message: String) : State()
    }

    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    fun run() {
        if (_state.value is State.Running) return
        _state.value = State.Running("Finding camera…")

        viewModelScope.launch {
            try {
                val found = withContext(Dispatchers.IO) {
                    repository.scanUsb().firstOrNull { it.mode == CameraUsbMode.Ptp }
                } ?: run {
                    _state.value = State.Error("No camera in PTP mode. Connect the camera and set USB to USB RAW CONV.")
                    return@launch
                }

                _state.value = State.Running("Enumerating stored images…")

                val result = heartbeat.usbMutex.withLock {
                    withContext(Dispatchers.IO) {
                        val conn = connectionFactory.open(found.device)
                            ?: throw IllegalStateException("Could not open camera USB interface.")
                        conn.use {
                            if (!conn.openSession()) throw IllegalStateException("Camera rejected OpenSession.")
                            val deviceInfoTx = conn.executeCommand(PtpConstants.GET_DEVICE_INFO)
                            val supportedOps = deviceInfoTx.data?.payload
                                ?.let { runCatching { parseDeviceInfo(it) }.getOrNull() }
                                ?.supportedOperations
                                ?: emptyList()
                            runImageTransferProbe(conn, found.productName, supportedOps)
                        }
                    }
                }

                _state.value = State.Done(result)
            } catch (e: Exception) {
                _state.value = State.Error(e.message ?: "Probe failed.")
            }
        }
    }

    fun reset() { _state.value = State.Idle }
}

private fun formatShareText(result: ImageTransferProbeResult): String = buildString {
    appendLine("IMAGE TRANSFER PROBE — FujiSync")
    result.cameraModel?.let { appendLine("Camera: $it") }
    appendLine("DeviceInfo advertises all 4 image ops: ${result.deviceInfoAdvertisesImageOps}")
    if (result.missingOperations.isNotEmpty()) appendLine("Missing: ${result.missingOperations.joinToString()}")
    appendLine("Storage IDs: ${result.storageIds.joinToString { "0x%08X".format(it) }.ifEmpty { "<none>" }}")
    appendLine("Object count: ${result.objectCount}")
    appendLine("Total: %.2fs".format(result.durationMs / 1000.0))
    appendLine()
    appendLine("Log:")
    result.log.forEach { appendLine("  $it") }
    if (result.objects.isNotEmpty()) {
        appendLine()
        appendLine("Objects (first ${result.objects.size}):")
        result.objects.forEach {
            appendLine("  handle=0x%08X  %s  %d bytes  \"%s\"  %s".format(
                it.handle, it.formatName, it.compressedSizeBytes, it.filename, it.captureDate,
            ))
        }
    }
    result.thumbSample?.let {
        appendLine()
        appendLine("Thumb sample: handle=0x%08X ok=${it.ok} bytes=${it.sizeBytes} jpeg=${it.looksLikeJpeg}".format(it.handle))
        appendLine("  header: ${it.headerHex}")
    }
}

@Composable
fun ImageTransferProbeScreen(
    viewModel: ImageTransferProbeViewModel,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val running = state is ImageTransferProbeViewModel.State.Running
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "IMAGE TRANSFER PROBE",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                letterSpacing = 0.4.sp,
                color = TextPrimary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (state is ImageTransferProbeViewModel.State.Done || state is ImageTransferProbeViewModel.State.Error) {
                    Text(
                        text = "RESET",
                        fontFamily = SansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        letterSpacing = 1.3.sp,
                        color = TextMuted,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { viewModel.reset() }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                    )
                }
                Text(
                    text = "CLOSE",
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 1.3.sp,
                    color = TextMuted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onClose)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                )
            }
        }

        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Border))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PanelLow)
                    .border(1.dp, if (running) Border else Gold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable(enabled = !running) { viewModel.run() }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (running) {
                    CircularProgressIndicator(color = Gold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = if (running) (state as ImageTransferProbeViewModel.State.Running).phase
                    else "RUN PROBE  (read-only — GetStorageIDs · GetObjectHandles · GetObjectInfo · GetThumb)",
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = if (running) TextMuted else TextPrimary,
                )
            }

            Text(
                text = "Checks whether this camera exposes stored images over standard PTP in the current " +
                    "USB RAW CONV./BACKUP RESTORE session. Reads a thumbnail as proof of transfer — stops " +
                    "there, since a full-size file exceeds the transport's 4 MiB container cap. Read-only.",
                fontFamily = SansFamily,
                fontSize = 11.sp,
                color = TextDim,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 10.dp),
            )

            when (val s = state) {
                is ImageTransferProbeViewModel.State.Error -> {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = s.message,
                        fontFamily = MonoFamily,
                        fontSize = 11.sp,
                        color = Gold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(PanelLow)
                            .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                    )
                }
                is ImageTransferProbeViewModel.State.Done -> {
                    Spacer(Modifier.height(24.dp))
                    ImageTransferProbeResultView(s.result)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "SHARE RESULTS",
                        fontFamily = SansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.3.sp,
                        color = Gold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PanelLow)
                            .border(1.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, formatShareText(s.result))
                                }
                                context.startActivity(Intent.createChooser(intent, "Share probe results"))
                            }
                            .padding(vertical = 14.dp),
                        textAlign = TextAlign.Center,
                    )
                }
                else -> Unit
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun ImageTransferProbeResultView(result: ImageTransferProbeResult) {
    result.cameraModel?.let {
        Text("Camera: $it", fontFamily = MonoFamily, fontSize = 11.sp, color = TextDim)
        Spacer(Modifier.height(8.dp))
    }
    SummaryRow("DeviceInfo advertises image ops", if (result.deviceInfoAdvertisesImageOps) "YES" else "NO (missing: ${result.missingOperations.joinToString()})")
    SummaryRow("Storage IDs", result.storageIds.joinToString { "0x%08X".format(it) }.ifEmpty { "<none>" })
    SummaryRow("Objects found", result.objectCount.toString())

    Spacer(Modifier.height(16.dp))
    result.thumbSample?.let { thumb ->
        Text(
            text = "THUMBNAIL PULL",
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            color = TextDim,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PanelLow)
                .border(1.dp, Border, RoundedCornerShape(10.dp))
                .padding(12.dp),
        ) {
            SummaryRow("GetThumb(handle=0x%08X)".format(thumb.handle), if (thumb.ok) "OK" else "0x%04X".format(thumb.responseCode))
            SummaryRow("Size", "${thumb.sizeBytes} bytes")
            SummaryRow("Valid JPEG header (FF D8)", if (thumb.looksLikeJpeg) "YES" else "NO")
            Text(
                text = "header: ${thumb.headerHex}",
                fontFamily = MonoFamily,
                fontSize = 10.sp,
                color = TextDim,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    if (result.objects.isNotEmpty()) {
        Text(
            text = "OBJECTS (first ${result.objects.size})",
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            color = TextDim,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(PanelLow)
                .border(1.dp, Border, RoundedCornerShape(10.dp)),
        ) {
            result.objects.forEachIndexed { index, obj ->
                if (index > 0) Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Border))
                ObjectRow(obj)
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    Text(
        text = "LOG",
        fontFamily = SansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        letterSpacing = 1.4.sp,
        color = TextDim,
        modifier = Modifier.padding(bottom = 6.dp),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PanelLow)
            .border(1.dp, Border, RoundedCornerShape(10.dp))
            .padding(12.dp),
    ) {
        result.log.forEach {
            Text(text = it, fontFamily = MonoFamily, fontSize = 10.5.sp, color = TextDim, lineHeight = 15.sp)
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        text = "Total: %.2fs".format(result.durationMs / 1000.0),
        fontFamily = MonoFamily,
        fontSize = 10.sp,
        color = TextDim,
    )
}

@Composable
private fun ObjectRow(obj: ImageObjectSummary) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
        Text(
            text = obj.filename.ifBlank { "<no filename>" },
            fontFamily = MonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = TextPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "handle=0x%08X  %s  %d bytes  thumb=%d bytes  %s".format(
                obj.handle, obj.formatName, obj.compressedSizeBytes, obj.thumbCompressedSizeBytes, obj.captureDate,
            ),
            fontFamily = MonoFamily,
            fontSize = 10.sp,
            color = TextDim,
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, fontFamily = SansFamily, fontSize = 11.5.sp, color = TextDim)
        Text(text = value, fontFamily = MonoFamily, fontSize = 11.5.sp, color = TextPrimary)
    }
}
