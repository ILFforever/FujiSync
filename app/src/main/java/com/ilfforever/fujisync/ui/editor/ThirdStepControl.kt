package com.ilfforever.fujisync.ui.editor

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ilfforever.fujisync.ui.model.formatExposureComp
import kotlin.math.roundToInt

@Composable
internal fun ThirdStepControl(
    value: Float,
    min: Float,
    max: Float,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit,
) {
    val valueSteps = (value * 3f).roundToInt()
    val minSteps = (min * 3f).roundToInt()
    val maxSteps = (max * 3f).roundToInt()

    InlineStepper(
        valueText = formatExposureComp(value),
        canDecrease = valueSteps > minSteps,
        canIncrease = valueSteps < maxSteps,
        onDecrease = { onValueChange((valueSteps - 1).coerceAtLeast(minSteps) / 3f) },
        onIncrease = { onValueChange((valueSteps + 1).coerceAtMost(maxSteps) / 3f) },
        modifier = modifier,
    )
}
