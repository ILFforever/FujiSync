package com.ilfforever.fujisync.ui.monitor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.IncomingShot
import com.ilfforever.fujisync.data.tether.ShotStatus
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import com.ilfforever.fujisync.ui.theme.Well

private val ThumbShape = RoundedCornerShape(8.dp)

/**
 * One shot in the session list: the camera's thumbnail, the file name, what it is and how
 * big, and on the right either how far the copy has got or the time it landed.
 */
@Composable
internal fun ShotRow(
    shot: IncomingShot,
    thumbnail: Bitmap?,
    showDivider: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(52.dp).clip(ThumbShape).background(Well)) {
                if (thumbnail != null) {
                    Image(
                        bitmap = thumbnail.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(52.dp),
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shot.filename,
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (shot.status == ShotStatus.Failed) shot.error.orEmpty() else "${shot.kind}  ${formatBytes(shot.sizeBytes)}",
                    fontFamily = SansFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = TextDim,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = shotTrailing(shot),
                fontFamily = MonoFamily,
                fontSize = 12.sp,
                color = when (shot.status) {
                    ShotStatus.Receiving -> Gold
                    ShotStatus.Saved -> TextMuted
                    ShotStatus.Failed -> TextDim
                },
            )
        }
        if (showDivider) {
            Box(modifier = Modifier.fillMaxWidth().padding(start = 80.dp).height(1.dp).background(Border))
        }
    }
}
