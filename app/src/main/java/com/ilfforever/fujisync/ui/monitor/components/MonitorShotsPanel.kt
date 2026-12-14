package com.ilfforever.fujisync.ui.monitor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.ShotPicture
import com.ilfforever.fujisync.data.tether.TetherShotState
import com.ilfforever.fujisync.ui.theme.ControlBg
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import com.ilfforever.fujisync.ui.theme.Well

/**
 * The shots and clips copied to the phone since the page opened, laid over the live picture:
 * the newest one big, then every file with how far it got or when it landed.
 */
@Composable
internal fun ColumnScope.MonitorShotsPanel(
    copied: TetherShotState,
    latest: ShotPicture?,
    thumbnails: Map<Int, Bitmap>,
    onDone: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "This session",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
            )
            Text(
                text = summary(copied),
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            )
        }
        Text(
            text = "DONE",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 2.4.sp,
            color = TextPrimary,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClickLabel = "Close the shots", onClick = onDone)
                .padding(12.dp),
        )
    }
    Column(
        modifier = Modifier
            .weight(1f, fill = false)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
    ) {
        latest?.bitmap?.let { picture ->
            val aspect = picture.width.toFloat() / picture.height.coerceAtLeast(1)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect.coerceIn(0.5f, 2.5f))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Well),
            ) {
                Image(
                    bitmap = picture.asImageBitmap(),
                    contentDescription = "The newest shot",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        if (copied.shots.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = 12.dp).clip(RoundedCornerShape(12.dp)).background(ControlBg)) {
                copied.shots.forEachIndexed { index, shot ->
                    ShotRow(shot = shot, thumbnail = thumbnails[shot.handle], showDivider = index != copied.shots.lastIndex)
                }
            }
        }
    }
}

private fun summary(copied: TetherShotState): String {
    val saved = copied.savedCount
    val folders = copied.shots.mapNotNull { it.savedTo }.distinct().joinToString(" and ")
    return when (saved) {
        0 -> "Nothing saved yet."
        1 -> "1 file saved to $folders."
        else -> "$saved files saved to $folders."
    }
}
