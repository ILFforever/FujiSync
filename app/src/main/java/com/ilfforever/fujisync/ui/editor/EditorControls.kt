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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.editor.components.ChipGrid
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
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
