package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.TetherExposureControl
import com.ilfforever.fujisync.data.tether.TetherReadouts
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** One readout: its label, the value the camera reports, the setting a tap opens, and its share of the row. */
private data class ReadoutCell(val label: String, val value: String?, val control: TetherExposureControl?, val weight: Float = 1f)

/**
 * The camera's settings as it reports them, like the info rows under a viewfinder: a small
 * uppercase label over each value. The first line is the exposure and battery; the second is
 * exposure compensation, white balance and film simulation. Tapping a setting opens its picker.
 */
@Composable
internal fun MonitorReadouts(
    readouts: TetherReadouts,
    onControlClick: ((TetherExposureControl) -> Unit)? = null,
    modifier: Modifier = Modifier,
    labelColor: Color = TextDim,
    valueColor: Color = TextPrimary,
) {
    val exposure = listOf(
        ReadoutCell("Shutter", readouts.shutter, TetherExposureControl.Shutter),
        ReadoutCell("Aperture", readouts.aperture, TetherExposureControl.Aperture),
        ReadoutCell("ISO", readouts.iso?.removePrefix("ISO "), TetherExposureControl.Iso),
        ReadoutCell("Battery", readouts.battery, null),
    )
    val look = listOf(
        ReadoutCell("Exp. comp", readouts.exposureComp, TetherExposureControl.ExposureComp),
        ReadoutCell("White bal.", readouts.whiteBalance, TetherExposureControl.WhiteBalance),
        ReadoutCell("Film", readouts.filmSimulation, TetherExposureControl.FilmSimulation, weight = 2f),
    )
    Column(modifier = modifier.fillMaxWidth()) {
        ReadoutLine(exposure, onControlClick, labelColor, valueColor)
        ReadoutLine(look, onControlClick, labelColor, valueColor)
    }
}

@Composable
private fun ReadoutLine(
    cells: List<ReadoutCell>,
    onControlClick: ((TetherExposureControl) -> Unit)?,
    labelColor: Color,
    valueColor: Color,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        cells.forEach { cell ->
            val control = cell.control
            val clickMod = if (control != null && onControlClick != null) {
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClickLabel = "Adjust ${cell.label}") { onControlClick(control) }
            } else {
                Modifier
            }
            Column(
                modifier = Modifier
                    .weight(cell.weight)
                    .then(clickMod)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
            ) {
                Text(
                    text = cell.label.uppercase(),
                    fontFamily = SansFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    color = labelColor,
                    maxLines = 1,
                )
                Text(
                    text = cell.value ?: "--",
                    fontFamily = MonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp,
                    color = if (cell.value != null) valueColor else labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
