package com.ilfforever.fujisync.ui.shots.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.IncomingShot
import com.ilfforever.fujisync.data.tether.ShotPicture
import com.ilfforever.fujisync.data.tether.ShotStatus
import com.ilfforever.fujisync.ui.components.PropRow
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import com.ilfforever.fujisync.ui.theme.Well

private val PanelShape = RoundedCornerShape(16.dp)
private const val EMPTY_ASPECT = 3f / 2f

/**
 * The newest shot, big: its picture as it arrived from the camera, then plain property rows
 * for the file, its size and where it went. Before the first shot, the same panel says what
 * to do, so the page never looks finished while it is still waiting.
 */
@Composable
internal fun LatestShotPanel(
    shot: IncomingShot?,
    picture: ShotPicture?,
    watching: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        val bitmap = picture?.bitmap
        val aspect = bitmap?.let { it.width.toFloat() / it.height.coerceAtLeast(1) } ?: EMPTY_ASPECT
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspect.coerceIn(0.5f, 2.5f))
                .clip(PanelShape)
                .background(if (bitmap != null) Well else PanelLow),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = shot?.filename,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                EmptyHint(shot = shot, watching = watching)
            }
        }
        if (shot != null) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = shot.filename.uppercase(),
                fontFamily = SansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                letterSpacing = 0.4.sp,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(8.dp))
            Column(modifier = Modifier.clip(PanelShape).background(PanelLow)) {
                PropRow(label = "Type", value = shot.kind)
                PropRow(label = "Size", value = formatBytes(shot.sizeBytes))
                PropRow(label = statusLabel(shot), value = statusValue(shot), isLast = true)
            }
        }
    }
}

@Composable
private fun EmptyHint(shot: IncomingShot?, watching: Boolean) {
    val (title, body) = when {
        shot != null -> "Receiving ${shot.filename}" to "The picture shows here once the camera sends it."
        watching -> "Take a shot on the camera" to "It is copied to the phone as you take it."
        else -> "Camera not connected" to "Plug it back in to keep shooting."
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
        Text(title, fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = TextPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(body, fontFamily = SansFamily, fontSize = 13.sp, lineHeight = 19.sp, color = TextMuted, textAlign = TextAlign.Center)
    }
}

private fun statusLabel(shot: IncomingShot): String = when (shot.status) {
    ShotStatus.Receiving -> "Receiving"
    ShotStatus.Saved -> "Saved in"
    ShotStatus.Failed -> "Not saved"
}

private fun statusValue(shot: IncomingShot): String = when (shot.status) {
    ShotStatus.Receiving -> "${shot.percent}%"
    ShotStatus.Saved -> shot.savedTo ?: "This phone"
    ShotStatus.Failed -> shot.error ?: "Transfer failed"
}
