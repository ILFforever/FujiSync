package com.ilfforever.fujisync.ui.monitor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.IncomingShot
import com.ilfforever.fujisync.data.tether.ShotStatus
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.Well

private val ThumbShape = RoundedCornerShape(8.dp)

/**
 * The newest shot copied to the phone, beside the shutter, the way a phone camera shows its
 * last picture. While the file is still coming over it is dimmed with the percentage on top.
 * Tapping it opens the session's shots.
 */
@Composable
internal fun LastShotButton(
    shot: IncomingShot,
    thumbnail: Bitmap?,
    onClick: () -> Unit,
    onDark: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val receiving = shot.status == ShotStatus.Receiving
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(ThumbShape)
            .background(Well)
            .border(1.dp, if (onDark) Color.White.copy(alpha = 0.35f) else Border, ThumbShape)
            .clickable(onClickLabel = "Open the shots copied to the phone", onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (thumbnail != null) {
            Image(
                bitmap = thumbnail.asImageBitmap(),
                contentDescription = "Last shot, ${shot.filename}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(if (receiving) 0.4f else 1f),
            )
        }
        if (receiving) {
            Text(
                text = "${shot.percent}%",
                fontFamily = MonoFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = Gold,
            )
        }
    }
}
