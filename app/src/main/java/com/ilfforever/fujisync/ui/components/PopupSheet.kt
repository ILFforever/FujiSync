package com.ilfforever.fujisync.ui.components

import android.animation.ValueAnimator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.adaptive.SheetPlacement
import com.ilfforever.fujisync.ui.adaptive.alignment
import com.ilfforever.fujisync.ui.adaptive.enter
import com.ilfforever.fujisync.ui.adaptive.exit
import com.ilfforever.fujisync.ui.adaptive.shape
import com.ilfforever.fujisync.ui.adaptive.sheetFrame
import com.ilfforever.fujisync.ui.adaptive.sheetPlacement
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.SheetBg
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** What a [PopupSheet] hands its content: a way to close with the sheet's own motion. */
class PopupSheetScope internal constructor(private val close: (Boolean) -> Unit) {
    /** Slides the sheet away, then calls the sheet's onDismiss. */
    fun dismiss(playHaptic: Boolean = true) = close(playHaptic)
}

/**
 * The popup frame used by the camera popups and the sync sheet's look: a small uppercase
 * label, an optional big title and one muted line, a close button, then the content.
 * Bottom sheet on phones, centred dialog on tablets. The body scrolls when it is taller
 * than the screen allows; the header stays put.
 *
 * Pass [label] as null for content that draws its own header (the restore check).
 */
@Composable
internal fun PopupSheet(
    label: String?,
    onDismiss: () -> Unit,
    title: String? = null,
    line: String? = null,
    /** False while work is running that closing would interrupt. */
    dismissible: Boolean = true,
    tablet: SheetPlacement = SheetPlacement.Dialog,
    content: @Composable ColumnScope.(PopupSheetScope) -> Unit,
) {
    val motionEnabled = ValueAnimator.areAnimatorsEnabled()
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(!motionEnabled) }
    val context = LocalContext.current
    val view = LocalView.current
    // The close below is remembered once, so read the newest onDismiss when it runs.
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    fun close(playHaptic: Boolean) {
        if (playHaptic) FujiHaptics.perform(context, view, FujiHapticEffect.SheetDismiss)
        if (!motionEnabled) { latestOnDismiss(); return }
        scope.launch { visible = false; delay(180); latestOnDismiss() }
    }
    val sheetScope = remember { PopupSheetScope { close(it) } }
    fun tryDismiss() { if (dismissible) close(true) }

    BackHandler(onBack = ::tryDismiss)
    LaunchedEffect(Unit) {
        visible = true
        FujiHaptics.perform(context, view, FujiHapticEffect.SheetOpen)
    }

    val scrim by animateFloatAsState(
        targetValue = if (visible) 0.6f else 0f,
        animationSpec = tween(if (visible) 170 else 120, easing = FastOutSlowInEasing),
        label = "popup-scrim",
    )
    val placement = sheetPlacement(tablet = tablet)
    val sheetShape = placement.shape(20.dp)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = scrim))
            .imePadding()
            .clickable(onClick = ::tryDismiss),
        contentAlignment = placement.alignment,
    ) {
        val maxSheetHeight = maxHeight * 0.92f
        AnimatedVisibility(visible = visible, enter = placement.enter(), exit = placement.exit()) {
            Column(
                modifier = Modifier
                    .sheetFrame(placement)
                    .heightIn(max = maxSheetHeight)
                    .clip(sheetShape)
                    .background(SheetBg)
                    .border(1.dp, Border, sheetShape)
                    .clickable(onClick = {})
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(top = 18.dp, bottom = 16.dp),
            ) {
                if (label != null) {
                    PopupSheetHeader(label, title, line, onClose = ::tryDismiss, closeEnabled = dismissible)
                }
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    content(sheetScope)
                }
            }
        }
    }
}

@Composable
private fun PopupSheetHeader(
    label: String,
    title: String?,
    line: String?,
    onClose: () -> Unit,
    closeEnabled: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            SectionLabel(text = label)
            if (title != null) {
                Text(
                    text = title,
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            if (line != null) {
                Text(
                    text = line,
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Box(
            modifier = Modifier
                .offset(x = 8.dp, y = (-6).dp)
                .size(40.dp)
                .clip(CircleShape)
                .clickable(enabled = closeEnabled, onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                IconClose,
                contentDescription = "Close",
                tint = if (closeEnabled) TextMuted else TextMuted.copy(alpha = 0.35f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
