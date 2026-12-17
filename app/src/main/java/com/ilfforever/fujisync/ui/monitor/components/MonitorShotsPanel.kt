package com.ilfforever.fujisync.ui.monitor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.data.tether.ShotPicture
import com.ilfforever.fujisync.data.tether.TetherShotState
import com.ilfforever.fujisync.ui.components.PopupSheetHeader
import com.ilfforever.fujisync.ui.theme.PanelHigh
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
    PopupSheetHeader(
        label = "This session",
        title = savedTitle(copied),
        line = savedWhere(copied),
        onClose = onDone,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp),
    )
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
            Column(modifier = Modifier.padding(top = 12.dp).clip(RoundedCornerShape(14.dp)).background(PanelHigh)) {
                copied.shots.forEachIndexed { index, shot ->
                    ShotRow(shot = shot, thumbnail = thumbnails[shot.handle], showDivider = index != copied.shots.lastIndex)
                }
            }
        }
    }
}

private fun savedTitle(copied: TetherShotState): String = when (val saved = copied.savedCount) {
    0 -> "Nothing saved yet"
    1 -> "1 file saved"
    else -> "$saved files saved"
}

/** Where the saved files went on the phone, or nothing before the first one lands. */
private fun savedWhere(copied: TetherShotState): String? {
    val folders = copied.shots.mapNotNull { it.savedTo }.distinct()
    return if (folders.isEmpty()) null else "In ${folders.joinToString(" and ")} on the phone."
}
