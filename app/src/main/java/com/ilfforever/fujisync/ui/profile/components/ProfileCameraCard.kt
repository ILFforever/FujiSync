package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** The camera the Profile page leads with: the one connected now, or the last one seen. */
internal data class ProfileCameraUi(
    val nickname: String,
    val model: String,
    val firmware: String,
    val serial: String,
    val connected: Boolean,
)

/** The camera the Profile page leads with: the connected one now, or the last one seen. */
@Composable
internal fun ProfileCameraSection(
    camera: ProfileCameraUi?,
    onManage: () -> Unit,
) {
    if (camera == null) EmptyCameraCard() else CameraHeroCard(camera, onManage)
}

/** "Manage cameras" with the saved count when there is more than one, for the right of the page title. */
@Composable
internal fun ManageCamerasLink(savedCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    if (savedCount <= 0) return
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (savedCount > 1) {
            Text(text = "$savedCount saved", fontFamily = SansFamily, fontSize = 13.sp, color = TextMuted)
            Spacer(Modifier.width(8.dp))
        }
        Text(text = "Manage cameras", fontFamily = SansFamily, fontSize = 13.sp, color = Gold)
        Icon(IconChevronRight, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
    }
}

/** Laid out like the connected camera's panel on Home: name, model, one status line, big photo. */
@Composable
private fun CameraHeroCard(camera: ProfileCameraUi, onClick: () -> Unit) {
    val statusColor = if (camera.connected) Gold else TextMuted
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .clickable(onClick = onClick),
    ) {
        CameraHeroImage(camera.model)
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp)) {
            // A camera nobody has renamed is called by its model, which is already the big line.
            SectionLabel(text = camera.nickname.takeIf { it != camera.model } ?: "My camera")
            Spacer(Modifier.height(8.dp))
            Text(
                text = camera.model,
                fontFamily = SansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                lineHeight = 44.sp,
                letterSpacing = (-0.5).sp,
                color = TextPrimary,
                maxLines = 1,
            )
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(statusColor))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (camera.connected) "Connected" else "Not connected",
                    fontFamily = SansFamily,
                    fontSize = 14.sp,
                    color = statusColor,
                )
            }
        }
    }
}

@Composable
private fun EmptyCameraCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Text(text = "No camera yet", fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 17.sp, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Connect a camera over USB-C and it will show here.",
            fontFamily = SansFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextMuted,
        )
    }
}

/**
 * Picks the camera to lead Profile with: the active session's camera if there is one (it stays
 * set after unplugging, so it is also the last one seen), otherwise the first saved camera.
 */
internal fun pickProfileCamera(
    labels: Map<String, String>,
    models: Map<String, String>,
    firmwares: Map<String, String>,
    activeSerial: String,
    activeModel: String,
    activeFirmware: String,
    connected: Boolean,
): ProfileCameraUi? {
    val serial = activeSerial.takeIf { it.isNotBlank() } ?: labels.keys.firstOrNull() ?: return null
    val isActive = serial == activeSerial
    val model = models[serial] ?: activeModel.takeIf { isActive && it.isNotBlank() } ?: labels[serial].orEmpty()
    if (model.isBlank()) return null
    return ProfileCameraUi(
        nickname = labels[serial] ?: model,
        model = model,
        firmware = firmwares[serial] ?: activeFirmware.takeIf { isActive }.orEmpty(),
        serial = serial,
        connected = isActive && connected,
    )
}
