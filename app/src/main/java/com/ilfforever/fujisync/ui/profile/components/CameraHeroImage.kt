package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.ilfforever.fujisync.ui.camera.cameraDrawable
import com.ilfforever.fujisync.ui.camera.cameraImageTuning

/**
 * The model's photo, pinned top-right of a camera card with its per-model tuning and faded
 * out toward the text on the left. Draws nothing for a model with no photo.
 */
@Composable
internal fun BoxScope.CameraHeroImage(model: String) {
    val drawableRes = cameraDrawable(model) ?: return
    val tuning = cameraImageTuning(model)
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
