package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.camera.cameraDrawable
import com.ilfforever.fujisync.ui.camera.cameraImageTuning
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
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

/**
 * Profile's camera hero. One saved camera reads "My camera"; with several saved it reads
 * "Recent camera" and shows how many are saved beside Manage, so the page never lists them all.
 */
@Composable
internal fun ProfileCameraSection(
    camera: ProfileCameraUi?,
    savedCount: Int,
    onManage: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(
                text = if (savedCount > 1) "Recent camera" else "My camera",
                modifier = Modifier.weight(1f),
            )
            if (savedCount > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onManage)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (savedCount > 1) {
                        Text(text = "$savedCount saved", fontFamily = SansFamily, fontSize = 13.sp, color = TextMuted)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(text = "Manage", fontFamily = SansFamily, fontSize = 13.sp, color = Gold)
                    Icon(IconChevronRight, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                }
            }
        }
        if (camera == null) EmptyCameraCard() else CameraHeroCard(camera, onManage)
    }
}

private val HeroHeight = 150.dp
private val StripHeight = 52.dp

@Composable
private fun CameraHeroCard(camera: ProfileCameraUi, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().height(HeroHeight)) {
                CameraPhoto(camera)
                Text(
                    text = camera.nickname,
                    fontFamily = SansFamily,
                    fontSize = 14.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp, end = 140.dp),
                )
                Text(
                    text = camera.model,
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 48.sp,
                    lineHeight = 50.sp,
                    letterSpacing = (-1).sp,
                    color = TextPrimary,
                    maxLines = 1,
                    modifier = Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 10.dp),
                )
            }
            Spacer(Modifier.height(StripHeight))
        }
        FrostedStrip(
            photoHeight = HeroHeight,
            barHeight = StripHeight,
            modifier = Modifier.align(Alignment.BottomStart),
            photo = { CameraPhoto(camera) },
        ) {
            Row(modifier = Modifier.fillMaxWidth().height(StripHeight), verticalAlignment = Alignment.CenterVertically) {
                FactCell(
                    label = "Status",
                    value = if (camera.connected) "Connected" else "Not connected",
                    valueColor = if (camera.connected) Gold else TextPrimary.copy(alpha = 0.78f),
                    first = true,
                )
                FactCell(label = "Firmware", value = camera.firmware.ifBlank { "Unknown" })
                FactCell(label = "Serial", value = shortSerial(camera.serial))
            }
        }
    }
}

/** The camera picture, fading in from the left. Drawn twice: sharp here, blurred behind the frosted strip. */
@Composable
private fun BoxScope.CameraPhoto(camera: ProfileCameraUi) {
    val drawableRes = cameraDrawable(camera.model) ?: return
    val tuning = cameraImageTuning(camera.model)
    Image(
        painter = painterResource(drawableRes),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .wrapContentSize(unbounded = true, align = Alignment.TopEnd)
            .requiredWidth(tuning.width)
            .requiredHeight(tuning.height)
            .offset(x = tuning.offsetX, y = tuning.offsetY)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.horizontalGradient(0f to Color.Transparent, 0.35f to Color.Black, 1f to Color.Black),
                    blendMode = BlendMode.DstIn,
                )
            },
    )
}

@Composable
private fun RowScope.FactCell(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    first: Boolean = false,
) {
    Row(modifier = Modifier.weight(1f).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
        if (!first) Box(modifier = Modifier.width(1.dp).fillMaxHeight().padding(vertical = 10.dp).background(Border))
        Column(
            modifier = Modifier.padding(start = if (first) 16.dp else 12.dp, end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = label, fontFamily = SansFamily, fontSize = 11.sp, color = TextMuted)
            Text(text = value, fontFamily = SansFamily, fontSize = 13.sp, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

private fun shortSerial(serial: String): String =
    if (serial.length > 6) "…" + serial.takeLast(4) else serial.ifBlank { "Unknown" }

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
