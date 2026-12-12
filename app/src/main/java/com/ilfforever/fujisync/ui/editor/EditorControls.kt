package com.ilfforever.fujisync.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.FilmSimBadgeImage
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.GoldDim
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

@Composable
internal fun EditorTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeight: androidx.compose.ui.unit.Dp = 0.dp,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        textStyle = textStyle,
        cursorBrush = androidx.compose.ui.graphics.SolidColor(TextPrimary),
        modifier = modifier
            .fillMaxWidth()
            .then(if (minHeight > 0.dp) Modifier.heightIn(min = minHeight) else Modifier),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.TopStart) {
                if (value.isBlank()) {
                    Text(
                        text = placeholder,
                        fontFamily = textStyle.fontFamily,
                        fontWeight = textStyle.fontWeight,
                        fontSize = textStyle.fontSize,
                        lineHeight = textStyle.lineHeight,
                        color = TextDim,
                    )
                }
                inner()
            }
        },
    )
}

@Composable
internal fun EditorSection(
    title: String,
    optional: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SectionLabel(text = title)
        if (optional) {
            Text(text = "Optional", fontFamily = SansFamily, fontSize = 12.sp, color = TextDim)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PanelLow)
            .border(1.dp, Border, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

/**
 * Film simulation family as underlined text tabs, then the family's sims as tiles.
 * The chosen sim gets a gold border.
 */
@Composable
internal fun FilmSimulationPicker(
    selected: String,
    selectedFamily: String,
    onFamilySelect: (String) -> Unit,
    onSelect: (String) -> Unit,
) {
    val family = filmSimFamilies.firstOrNull { it.label == selectedFamily } ?: filmSimFamilyFor(selected)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        filmSimFamilies.forEach { item ->
            val active = item.label == family.label
            Column(
                modifier = Modifier
                    .clickable { onFamilySelect(item.label) }
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = item.label,
                    fontFamily = SansFamily,
                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                    fontSize = 14.sp,
                    color = if (active) TextPrimary else TextMuted,
                    maxLines = 1,
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(if (active) 24.dp else 0.dp)
                        .height(2.dp)
                        .background(Gold),
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        family.sims.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { option ->
                    FilmSimTile(
                        sim = option,
                        active = option == selected,
                        onClick = { onSelect(option) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FilmSimTile(sim: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(PanelHigh)
            .border(if (active) 1.5.dp else 1.dp, if (active) Gold else Border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilmSimBadgeImage(sim = sim, size = 20.dp)
        Text(
            text = sim,
            fontFamily = SansFamily,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 17.sp,
            color = if (active) TextPrimary else TextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun GrainEffectControl(
    icon: ImageVector,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val strength = when {
        selected.startsWith("Strong") -> "Strong"
        selected.startsWith("Weak") -> "Weak"
        else -> "Off"
    }
    val size = when {
        selected.endsWith("Large") -> "Large"
        else -> "Small"
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ControlLabel(label = "Grain Effect", icon = icon)
        ChipGrid(options = listOf("Off", "Weak", "Strong"), selected = strength) { newStrength ->
            if (newStrength == "Off") onSelect("Off")
            else onSelect("$newStrength $size")
        }
        ChipGrid(options = listOf("Small", "Large"), selected = size, enabled = strength != "Off") { newSize ->
            onSelect("$strength $newSize")
        }
    }
}

@Composable
internal fun ChipControl(
    label: String,
    icon: ImageVector,
    options: List<String>,
    selected: String,
    enabled: Boolean = true,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ControlLabel(label = label, icon = icon, enabled = enabled)
        ChipGrid(options = options, selected = selected, enabled = enabled, onSelect = onSelect)
    }
}

/**
 * The options as one joined segmented control, with a gold fill on the chosen one.
 * Short option lists sit on one row; long labels wrap to two per row.
 */
@Composable
internal fun ChipGrid(
    options: List<String>,
    selected: String,
    enabled: Boolean = true,
    onSelect: (String) -> Unit,
) {
    val perRow = if (options.size <= 4 && options.all { it.length <= 9 }) options.size else 2
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) PanelHigh else PanelLow)
            .padding(3.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.chunked(perRow.coerceAtLeast(1)).forEach { rowOptions ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                rowOptions.forEach { option ->
                    val active = option == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    active && enabled -> Gold
                                    active -> GoldDim.copy(alpha = 0.28f)
                                    else -> Color.Transparent
                                },
                            )
                            .clickable(enabled = enabled) { onSelect(option) }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option,
                            fontFamily = SansFamily,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 13.sp,
                            color = when {
                                active && enabled -> Bg
                                active -> Gold.copy(alpha = 0.82f)
                                !enabled -> TextDim
                                else -> TextMuted
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                repeat(perRow - rowOptions.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun StepperControl(
    label: String,
    icon: ImageVector?,
    value: Int,
    min: Int,
    max: Int,
    step: Int = 1,
    valueText: String = value.signedDisplay(),
    modifier: Modifier = Modifier,
    onValueChange: (Int) -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ControlLabel(label = label, icon = icon, modifier = Modifier.weight(1f))
        InlineStepper(
            valueText = valueText,
            canDecrease = value > min,
            canIncrease = value < max,
            onDecrease = { onValueChange((value - step).coerceAtLeast(min)) },
            onIncrease = { onValueChange((value + step).coerceAtMost(max)) },
        )
    }
}

@Composable
internal fun HalfStepControl(
    label: String,
    icon: ImageVector?,
    value: Float,
    min: Float,
    max: Float,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ControlLabel(label = label, icon = icon, modifier = Modifier.weight(1f))
        InlineStepper(
            valueText = value.signedDisplay(),
            canDecrease = value > min,
            canIncrease = value < max,
            onDecrease = { onValueChange((value - 0.5f).coerceAtLeast(min)) },
            onIncrease = { onValueChange((value + 0.5f).coerceAtMost(max)) },
        )
    }
}

/** − value + on one line, shared by every stepper in the editor. */
@Composable
internal fun InlineStepper(
    valueText: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton("−", enabled = canDecrease, onClick = onDecrease)
        Text(
            text = valueText,
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.width(60.dp),
        )
        StepButton("+", enabled = canIncrease, onClick = onIncrease)
    }
}

@Composable
internal fun StepButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(PanelHigh)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontFamily = SansFamily, fontSize = 18.sp, color = if (enabled) TextPrimary else TextDim)
    }
}

/** A control's name. The icon parameter is kept for callers; the restyle shows text only. */
@Composable
internal fun ControlLabel(
    label: String,
    @Suppress("UNUSED_PARAMETER") icon: ImageVector?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Text(
        text = label,
        fontFamily = SansFamily,
        fontSize = 14.sp,
        color = if (enabled) TextPrimary else TextDim,
        modifier = modifier,
    )
}

@Composable
internal fun OptionalFieldHeader(
    label: String,
    icon: ImageVector,
    isSet: Boolean,
    onClear: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ControlLabel(label = label, icon = icon)
        if (isSet) {
            Text(
                text = "Clear",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                color = Gold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onClear)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SensorGenCheckboxes(
    selected: List<Int>,
    onChanged: (List<Int>) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (1..5).forEach { gen ->
            val active = gen in selected
            val shape = RoundedCornerShape(10.dp)
            Box(
                modifier = Modifier
                    .clip(shape)
                    .background(PanelHigh)
                    .border(if (active) 1.5.dp else 1.dp, if (active) Gold else Border, shape)
                    .clickable {
                        onChanged(
                            if (active) selected - gen else (selected + gen).sorted()
                        )
                    }
                    .padding(horizontal = 13.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "X-Trans $gen",
                    fontFamily = SansFamily,
                    fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                    fontSize = 13.5.sp,
                    color = if (active) TextPrimary else TextMuted,
                    maxLines = 1,
                )
            }
        }
    }
}
