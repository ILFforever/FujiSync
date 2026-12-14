package com.ilfforever.fujisync.ui.monitor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.flow.StateFlow

/** The tether picture: the latest live view JPEG from the camera, drawn as an image. */
@Composable
internal fun TetherPicture(frames: StateFlow<Bitmap?>, modifier: Modifier = Modifier) {
    val frame by frames.collectAsState()
    val bitmap = frame ?: return
    val image = remember(bitmap) { bitmap.asImageBitmap() }
    Image(
        bitmap = image,
        contentDescription = "Live view from the camera",
        contentScale = ContentScale.Fit,
        modifier = modifier.fillMaxSize(),
    )
}
