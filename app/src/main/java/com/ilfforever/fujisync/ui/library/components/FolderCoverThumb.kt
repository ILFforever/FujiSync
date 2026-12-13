package com.ilfforever.fujisync.ui.library.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.FilmSimBadgeImage
import com.ilfforever.fujisync.ui.components.decodeSampledBitmap
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.PanelHigh
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A folder's square picture in the album list. In order of preference: the folder's cover photo,
 * the film sims of up to four recipes inside it as a 2 x 2 grid, or its emoji on the folder color.
 */
@Composable
internal fun FolderCoverThumb(
    coverUri: String?,
    sims: List<String>,
    emoji: String,
    accent: Color,
    size: Dp = 64.dp,
) {
    val shape = RoundedCornerShape(10.dp)
    val context = LocalContext.current
    val maxPx = with(LocalDensity.current) { size.roundToPx() * 2 }
    val cover by produceState<ImageBitmap?>(null, coverUri, maxPx) {
        val uri = coverUri?.let { Uri.parse(it) } ?: return@produceState
        value = withContext(Dispatchers.IO) { runCatching { decodeSampledBitmap(context, uri, maxPx) }.getOrNull() }
    }
    Box(modifier = Modifier.size(size).clip(shape).background(Bg), contentAlignment = Alignment.Center) {
        val bitmap = cover
        when {
            bitmap != null -> Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            coverUri == null && sims.isNotEmpty() -> SimGrid(sims = sims.take(4), cell = (size - 2.dp) / 2)
            coverUri == null -> Box(
                modifier = Modifier.fillMaxSize().background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = emoji, fontSize = 26.sp)
            }
        }
    }
}

/** Two rows of two film sim badges with a 2dp gap; empty cells stay as a plain tile. */
@Composable
private fun SimGrid(sims: List<String>, cell: Dp) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        for (rowStart in 0 until 4 step 2) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (idx in rowStart until rowStart + 2) {
                    Box(modifier = Modifier.size(cell).background(PanelHigh), contentAlignment = Alignment.Center) {
                        sims.getOrNull(idx)?.let { FilmSimBadgeImage(sim = it, size = cell) }
                    }
                }
            }
        }
    }
}
