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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.tether.TetherExposureControl
import com.ilfforever.fujisync.data.tether.TetherReadouts
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The camera's exposure as it reports it, in one line like the info row under a viewfinder:
 * a small uppercase label over each value. Tapping Shutter, Aperture, or ISO opens its picker.
 */
@Composable
internal fun MonitorReadouts(
    readouts: TetherReadouts,
    onControlClick: ((TetherExposureControl) -> Unit)? = null,
    modifier: Modifier = Modifier,
    labelColor: Color = TextDim,
    valueColor: Color = TextPrimary,
) {
    val cells = listOf(
        Triple("Shutter", readouts.shutter, TetherExposureControl.Shutter),
        Triple("Aperture", readouts.aperture, TetherExposureControl.Aperture),
        Triple("ISO", readouts.iso?.removePrefix("ISO "), TetherExposureControl.Iso),
        Triple("Battery", readouts.battery, null),
    )
    Row(modifier = modifier.fillMaxWidth()) {
        cells.forEach { (label, value, control) ->
            val clickMod = if (control != null && onControlClick != null) {
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClickLabel = "Adjust $label") { onControlClick(control) }
            } else {
                Modifier
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(clickMod)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
            ) {
                Text(
                    text = label.uppercase(),
                    fontFamily = SansFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    color = labelColor,
                )
                Text(
                    text = value ?: "--",
                    fontFamily = MonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp,
                    color = if (value != null) valueColor else labelColor,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}
