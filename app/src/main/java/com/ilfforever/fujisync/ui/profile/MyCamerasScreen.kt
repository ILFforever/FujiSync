package com.ilfforever.fujisync.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.DeleteConfirmDialog
import com.ilfforever.fujisync.ui.profile.components.CameraActionSheet
import com.ilfforever.fujisync.ui.profile.components.CameraRenameDialog
import com.ilfforever.fujisync.ui.profile.components.LastCameraHero
import com.ilfforever.fujisync.ui.profile.components.ProfileGroupLabel
import com.ilfforever.fujisync.ui.profile.components.ProfileInsetDivider
import com.ilfforever.fujisync.ui.profile.components.ProfileSubPage
import com.ilfforever.fujisync.ui.profile.components.SavedCameraRow
import com.ilfforever.fujisync.ui.profile.components.pickProfileCamera
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * My cameras: the camera connected now (or last seen) as a large card, then every other saved
 * camera as a short row. Each has a more button for rename, reset name and remove.
 */
@Composable
internal fun MyCamerasScreen(
    cameraLabels: Map<String, String>,
    cameraModels: Map<String, String>,
    cameraFirmwares: Map<String, String>,
    activeCameraSerial: String,
    activeCameraModel: String,
    activeCameraFirmware: String,
    cameraConnected: Boolean,
    onRenameCameraLabel: (String, String) -> Unit,
    onDeleteCamera: (String) -> Unit,
    onResetCameraLabel: (String) -> Unit,
    onBack: () -> Unit,
) {
    var menuSerial by remember { mutableStateOf<String?>(null) }
    var renamingSerial by remember { mutableStateOf<String?>(null) }
    var deletingSerial by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = menuSerial != null) { menuSerial = null }

    val hero = pickProfileCamera(
        labels = cameraLabels,
        models = cameraModels,
        firmwares = cameraFirmwares,
        activeSerial = activeCameraSerial,
        activeModel = activeCameraModel,
        activeFirmware = activeCameraFirmware,
        connected = cameraConnected,
    )?.takeIf { it.serial in cameraLabels }
    val others = cameraLabels.keys.filter { it != hero?.serial }

    Box(modifier = Modifier.fillMaxSize()) {
        ProfileSubPage(title = "My cameras", onBack = onBack) {
            if (cameraLabels.isEmpty()) {
                Spacer(Modifier.height(20.dp))
                EmptyCamerasNote()
            }
            if (hero != null) {
                ProfileGroupLabel("Last connected")
                LastCameraHero(camera = hero, onOpenMenu = { menuSerial = hero.serial })
            }
            if (others.isNotEmpty()) {
                ProfileGroupLabel("Saved cameras")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(PanelLow),
                ) {
                    others.forEachIndexed { index, serial ->
                        if (index > 0) ProfileInsetDivider(start = 88)
                        val name = cameraLabels[serial].orEmpty()
                        val model = cameraModels[serial]
                            ?: activeCameraModel.takeIf { serial == activeCameraSerial && it.isNotBlank() }
                            ?: name
                        SavedCameraRow(model = model, nickname = name, onOpenMenu = { menuSerial = serial })
                    }
                }
            }
        }

        menuSerial?.let { serial ->
            val name = cameraLabels[serial] ?: return@let
            CameraActionSheet(
                name = name,
                onRename = {
                    renamingSerial = serial
                    menuSerial = null
                },
                onReset = {
                    onResetCameraLabel(serial)
                    menuSerial = null
                },
                onDelete = {
                    deletingSerial = serial
                    menuSerial = null
                },
                onDismiss = { menuSerial = null },
            )
        }

        renamingSerial?.let { serial ->
            val currentName = cameraLabels[serial] ?: return@let
            CameraRenameDialog(
                currentName = currentName,
                onSave = { newName ->
                    onRenameCameraLabel(serial, newName)
                    renamingSerial = null
                },
                onDismiss = { renamingSerial = null },
            )
        }

        deletingSerial?.let { serial ->
            val name = cameraLabels[serial] ?: return@let
            DeleteConfirmDialog(
                title = "Remove “$name”?",
                body = "This removes the camera from your saved cameras. Library recipes and slot backups stay as they are.",
                confirmLabel = "Remove camera",
                eyebrow = "REMOVE",
                onConfirm = { onDeleteCamera(serial) },
                onDismiss = { deletingSerial = null },
            )
        }
    }
}

@Composable
private fun EmptyCamerasNote() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Text(text = "No cameras yet", fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 17.sp, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Plug a camera in over USB-C and it's saved here.",
            fontFamily = SansFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextMuted,
        )
    }
}
