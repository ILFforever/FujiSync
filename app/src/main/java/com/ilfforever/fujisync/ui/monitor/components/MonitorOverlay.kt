package com.ilfforever.fujisync.ui.monitor.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.PanelLow

private val SidePanelWidth = 380.dp
private const val UPRIGHT_MAX_SHARE = 0.72f

/**
 * A panel laid over the live picture, so the picture keeps its size underneath. Upright it rises
 * from the bottom and takes at most about three quarters of the height; sideways it stands on
 * the right edge. Tapping the dimmed picture, or Back, closes it.
 */
@Composable
internal fun MonitorOverlay(
    sideways: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(onBack = onDismiss)
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "Close",
                    onClick = onDismiss,
                ),
        )
        val panel = if (sideways) {
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(SidePanelWidth)
                .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp))
                .background(PanelLow)
                .statusBarsPadding()
                .navigationBarsPadding()
        } else {
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = maxHeight * UPRIGHT_MAX_SHARE)
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(PanelLow)
                .navigationBarsPadding()
        }
        // Taps inside the panel stay in the panel.
        Column(modifier = panel.pointerInput(Unit) { detectTapGestures { } }, content = content)
    }
}
