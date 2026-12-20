package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import kotlinx.coroutines.delay

private const val TOTAL_SLOTS = 7

/**
 * Full-screen overlay shown while the app reads C1 to C7 from the camera.
 * A seven-stop meter fills one stop per slot read, and the last recipe read
 * shows under it. Fades out half a second after the read finishes.
 */
@Composable
internal fun SlotReadingOverlay(
    currentSlotIndex: Int,
    loadedSlots: List<RecipeUiModel>,
    isDone: Boolean,
    onDismissed: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    LaunchedEffect(currentSlotIndex, isDone) {
        if (!isDone && currentSlotIndex in 0 until TOTAL_SLOTS) {
            FujiHaptics.performStepClick(context, view, step = currentSlotIndex, total = TOTAL_SLOTS)
        }
    }

    LaunchedEffect(isDone) {
        if (isDone) {
            delay(500)
            visible = false
            delay(200)
            onDismissed()
        }
    }

    val readCount = if (isDone) TOTAL_SLOTS else loadedSlots.size.coerceAtMost(TOTAL_SLOTS)

    // The backdrop is mounted at once and stays opaque; only the content fades.
    // Fading the backdrop in would briefly show the camera image behind it.
    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "reading-content-alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.97f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .graphicsLayer { alpha = contentAlpha }
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SectionLabel(text = "Your camera")
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Reading the slots",
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                letterSpacing = (-0.2).sp,
                color = TextPrimary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = readingLine(currentSlotIndex, isDone),
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
            )
            Spacer(Modifier.height(30.dp))
            SlotReadMeter(
                readCount = readCount,
                activeIndex = if (isDone) -1 else currentSlotIndex,
                total = TOTAL_SLOTS,
                modifier = Modifier.width(300.dp),
            )
            Spacer(Modifier.height(44.dp))
            LastReadRecipe(recipe = loadedSlots.lastOrNull())
        }
    }
}

private fun readingLine(currentSlotIndex: Int, isDone: Boolean): String = when {
    isDone -> "All seven slots read."
    currentSlotIndex < 0 -> "Starting the read."
    else -> "Slot ${currentSlotIndex + 1} of $TOTAL_SLOTS."
}

/** The last recipe read, crossfading as each new slot comes in. Keeps its height while empty. */
@Composable
private fun LastReadRecipe(recipe: RecipeUiModel?) {
    Crossfade(
        targetState = recipe,
        animationSpec = tween(250, easing = FastOutSlowInEasing),
        label = "last-read",
        modifier = Modifier
            .width(300.dp)
            .height(84.dp),
    ) { shown ->
        if (shown != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SectionLabel(text = "${shown.slot} read")
                Spacer(Modifier.height(8.dp))
                Text(
                    text = shown.name.uppercase(),
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    letterSpacing = 0.6.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = shown.sim,
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    color = TextMuted,
                )
            }
        }
    }
}
