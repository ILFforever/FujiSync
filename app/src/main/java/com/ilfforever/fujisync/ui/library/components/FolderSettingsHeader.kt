package com.ilfforever.fujisync.ui.library.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.decodeSampledBitmap
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Top of the folder settings sheet. With a cover photo, the photo fills the header and fades into
 * the sheet; without one, the folder color fades down behind its emoji. The name and recipe count
 * sit at the bottom left, Done at the top right.
 */
@Composable
internal fun FolderSettingsHeader(
    name: String,
    count: Int,
    coverUri: String?,
    emoji: String,
    accent: Color,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val maxPx = with(LocalDensity.current) { LocalConfiguration.current.screenWidthDp.dp.roundToPx() }
    val cover by produceState<ImageBitmap?>(null, coverUri, maxPx) {
        val uri = coverUri?.let { Uri.parse(it) } ?: return@produceState
        value = withContext(Dispatchers.IO) { runCatching { decodeSampledBitmap(context, uri, maxPx) }.getOrNull() }
    }
    val bitmap = cover
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (coverUri != null) 168.dp else 136.dp),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (coverUri == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.24f), Color.Transparent))),
            )
            Text(
                text = emoji,
                fontSize = 34.sp,
                modifier = Modifier.padding(start = 20.dp, top = 20.dp),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.35f to Color.Transparent,
                        1f to LibrarySheetBg.copy(alpha = 0.95f),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, end = 20.dp, bottom = 14.dp),
        ) {
            Text(
                text = name,
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.3).sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (count == 1) "1 recipe" else "$count recipes",
                fontFamily = SansFamily,
                fontSize = 14.sp,
                color = TextMuted,
            )
        }
        Text(
            text = "Done",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = Gold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (coverUri != null) Bg.copy(alpha = 0.55f) else Color.Transparent)
                .clickable(onClick = onDone)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}
