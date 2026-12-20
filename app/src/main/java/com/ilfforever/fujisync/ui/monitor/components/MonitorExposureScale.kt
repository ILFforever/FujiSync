package com.ilfforever.fujisync.ui.monitor.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.TetherExposureControl
import com.ilfforever.fujisync.data.tether.TetherExposurePickerState
import com.ilfforever.fujisync.data.tether.TetherPropOption
import com.ilfforever.fujisync.ui.components.PopupSheetHeader
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

private val StopWidth = 76.dp
/** White balance and film simulation names are words, not numbers, so their stops are wider. */
private val WideStopWidth = 120.dp
private val PanelMaxWidth = 560.dp

/**
 * A camera setting (shutter speed, aperture, ISO, exposure compensation, white balance or film
 * simulation) as a sliding scale along the bottom, so the live picture stays
 * in view while it changes. The camera's value sits in the middle in gold; a tap on another stop
 * sets it. When the camera's dial or an auto mode is in charge, the value shows with a short note.
 */
@Composable
internal fun MonitorExposureScale(
    picker: TetherExposurePickerState,
    onSelect: (TetherExposureControl, ByteArray) -> Unit,
    onDismiss: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val current = picker.options.firstOrNull { it.selected }?.label
    val locked = !picker.writable && current != null
    Box(modifier = Modifier.fillMaxSize()) {
        // Taps on the picture close the scale; the picture is not dimmed.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "Close",
                    onClick = onDismiss,
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = PanelMaxWidth)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(PanelLow)
                .navigationBarsPadding()
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(top = 18.dp, bottom = 18.dp),
        ) {
            PopupSheetHeader(
                label = picker.control.title,
                title = if (locked) current else null,
                line = if (locked) "The camera sets this right now." else null,
                onClose = onDismiss,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            when {
                picker.loading -> ScaleNote("Reading the steps from the camera…")
                locked -> LockedNote(picker.control)
                picker.options.isEmpty() -> ScaleNote(picker.error ?: "The camera listed no steps for this.")
                else -> {
                    ExposureStops(
                        options = scaleOrder(picker.control, picker.options),
                        stopWidth = if (picker.control.isNamed) WideStopWidth else StopWidth,
                        onPick = { onSelect(picker.control, it.payload) },
                    )
                    ScaleNote("Slide the scale, then tap a value to set it on the camera.", center = true)
                }
            }
        }
    }
}

@Composable
private fun ExposureStops(options: List<TetherPropOption>, stopWidth: Dp, onPick: (TetherPropOption) -> Unit) {
    val start = options.indexOfFirst { it.selected }.coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = start)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(top = 18.dp).height(64.dp)) {
        // Side padding lets the first and last stops reach the middle, where the current one sits.
        val side = ((maxWidth - stopWidth) / 2).coerceAtLeast(0.dp)
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = side),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(options, key = { index, option -> "$index:${option.label}" }) { _, option ->
                ScaleStop(option, width = stopWidth, onClick = { onPick(option) })
            }
        }
        Box(
            modifier = Modifier.matchParentSize().background(
                Brush.horizontalGradient(
                    0f to PanelLow,
                    0.28f to Color.Transparent,
                    0.72f to Color.Transparent,
                    1f to PanelLow,
                ),
            ),
        )
    }
}

@Composable
private fun ScaleStop(option: TetherPropOption, width: Dp, onClick: () -> Unit) {
    val on = option.selected
    Column(
        modifier = Modifier
            .width(width)
            .height(64.dp)
            .semantics { selected = on }
            .clickable(role = Role.Button, onClickLabel = "Set ${option.label}", onClick = onClick)
            .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = option.label,
            fontFamily = SansFamily,
            fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = if (on) 18.sp else 15.sp,
            color = if (on) Gold else TextMuted,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(if (on) 18.dp else 10.dp)
                .background(if (on) Gold else Border),
        )
    }
}

@Composable
private fun LockedNote(control: TetherExposureControl) {
    val text = when (control) {
        TetherExposureControl.Shutter -> lockedByDial("shutter speed")
        TetherExposureControl.Aperture -> lockedByDial("aperture")
        TetherExposureControl.Iso -> lockedByDial("ISO")
        TetherExposureControl.ExposureComp ->
            "The camera isn't taking exposure compensation from here right now. " +
                "In manual exposure with a fixed ISO there is nothing for it to change."
        TetherExposureControl.WhiteBalance, TetherExposureControl.FilmSimulation ->
            "The camera isn't taking the ${control.title.lowercase()} from here right now. " +
                "A custom setting or a mode on the camera may be holding it."
    }
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextMuted,
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 18.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PanelHigh)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    )
}

@Composable
private fun ScaleNote(text: String, center: Boolean = false) {
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = TextMuted,
        textAlign = if (center) TextAlign.Center else TextAlign.Start,
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 14.dp),
    )
}

private fun lockedByDial(what: String) =
    "A dial or an auto mode on the camera is in charge of the $what. Change it there, and the new value shows here."

/** True for settings picked by name rather than by number. */
private val TetherExposureControl.isNamed: Boolean
    get() = this == TetherExposureControl.WhiteBalance || this == TetherExposureControl.FilmSimulation

/** Low to high from left to right. ISO comes from the camera high first, with Auto last. */
private fun scaleOrder(control: TetherExposureControl, options: List<TetherPropOption>): List<TetherPropOption> {
    if (control != TetherExposureControl.Iso) return options
    val (autos, numbers) = options.partition { it.label.startsWith("Auto") }
    return numbers.reversed() + autos
}
