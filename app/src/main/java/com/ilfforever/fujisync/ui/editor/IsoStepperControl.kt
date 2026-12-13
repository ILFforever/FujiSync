package com.ilfforever.fujisync.ui.editor

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

internal val cameraIsoValues = listOf(
    50, 64, 80, 100, 125, 160, 200, 250, 320, 400, 500, 640,
    800, 1000, 1250, 1600, 2000, 2500, 3200, 4000, 5000, 6400,
    8000, 10000, 12800, 16000, 20000, 25600, 32000, 40000, 51200,
)

internal fun previousIso(value: Int?): Int? = when (value) {
    null -> null
    else -> cameraIsoValues.lastOrNull { it < value }
}

internal fun nextIso(value: Int?): Int? = when (value) {
    null -> cameraIsoValues.first()
    else -> cameraIsoValues.firstOrNull { it > value }
}

@Composable
internal fun IsoStepperControl(
    value: Int?,
    modifier: Modifier = Modifier,
    onValueChange: (Int?) -> Unit,
) {
    val previous = previousIso(value)
    val next = nextIso(value)
    InlineStepper(
        valueText = value?.toString() ?: "Any",
        canDecrease = value != null,
        canIncrease = next != null,
        onDecrease = { onValueChange(previous) },
        onIncrease = { onValueChange(next) },
        modifier = modifier,
    )
}
