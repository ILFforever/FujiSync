package com.ilfforever.fujisync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.capability.CameraCapability
import com.ilfforever.fujisync.ui.camera.CameraCardUiModel
import com.ilfforever.fujisync.ui.components.CameraCapabilityCard
import com.ilfforever.fujisync.ui.components.IconBatteryCharging
import com.ilfforever.fujisync.ui.components.IconCamera
import com.ilfforever.fujisync.ui.components.IconEdit
import com.ilfforever.fujisync.ui.components.IconTool
import com.ilfforever.fujisync.ui.components.IconUSB
import com.ilfforever.fujisync.ui.components.PanelButton
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.SheetNote
import com.ilfforever.fujisync.ui.components.SheetPanel
import com.ilfforever.fujisync.ui.components.SheetPanelDivider
import com.ilfforever.fujisync.ui.components.SheetStatRow
import com.ilfforever.fujisync.ui.profile.components.CameraRenameSheet
import com.ilfforever.fujisync.ui.model.capabilityProfile
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.ControlBg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The connected camera's details: a gold strip saying it is plugged in, then firmware,
 * battery and USB ID. Rename swaps this popup for the camera rename popup, and saving
 * or closing that one comes back here.
 */
@Composable
internal fun CameraDetailSheet(
    camera: CameraCardUiModel,
    name: String,
    onRename: (String) -> Unit,
    onClose: () -> Unit,
    capability: CameraCapability = CameraCapability.Unknown,
) {
    var renaming by remember { mutableStateOf(false) }
    var openRename by remember { mutableStateOf(false) }

    if (renaming) {
        CameraRenameSheet(
            currentName = name,
            onSave = { newName ->
                onRename(newName)
                renaming = false
            },
            onDismiss = { renaming = false },
        )
        return
    }

    PopupSheet(
        label = camera.model.ifBlank { "Camera" },
        title = name,
        onDismiss = {
            if (openRename) {
                openRename = false
                renaming = true
            } else {
                onClose()
            }
        },
    ) { sheet ->
        PluggedInStrip(connected = camera.connected, modifier = Modifier.padding(top = 18.dp))
        SheetPanel(modifier = Modifier.padding(top = 10.dp)) {
            SheetStatRow(label = "Firmware", value = camera.firmware.ifBlank { "—" }, icon = IconTool)
            SheetPanelDivider()
            SheetStatRow(label = "Battery", value = camera.battery.ifBlank { "—" }, icon = IconBatteryCharging)
            SheetPanelDivider()
            SheetStatRow(label = "USB ID", value = camera.usbId.ifBlank { "—" }, icon = IconUSB, monospace = true)
        }
        CameraCapabilityCard(
            profile = capabilityProfile(capability),
            modifier = Modifier.padding(top = 10.dp),
            background = ControlBg,
            borderColor = Border,
        )
        Spacer(Modifier.height(12.dp))
        PanelButton(
            label = "Rename camera",
            icon = IconEdit,
            onClick = {
                if (!openRename) {
                    openRename = true
                    sheet.dismiss()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        SheetNote(text = "To disconnect, unplug the USB cable.", modifier = Modifier.padding(top = 14.dp))
    }
}

/** The one gold touch on the details popup: whether the camera is on the cable now. */
@Composable
private fun PluggedInStrip(connected: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Gold.copy(alpha = if (connected) 0.10f else 0.04f))
            .border(1.dp, Gold.copy(alpha = if (connected) 0.28f else 0.12f), shape)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(IconCamera, contentDescription = null, tint = if (connected) Gold else TextMuted, modifier = Modifier.size(22.dp))
        Text(
            text = if (connected) "Plugged in and ready" else "Not plugged in",
            fontFamily = SansFamily,
            fontSize = 15.sp,
            color = if (connected) TextPrimary else TextMuted,
            modifier = Modifier.weight(1f),
        )
        Text(text = "USB-C", fontFamily = SansFamily, fontSize = 13.sp, color = if (connected) Gold else TextMuted)
    }
}
