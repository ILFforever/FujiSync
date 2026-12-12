package com.ilfforever.fujisync.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconCamera
import com.ilfforever.fujisync.ui.components.IconExposureComp
import com.ilfforever.fujisync.ui.components.IconISO
import com.ilfforever.fujisync.ui.editor.EditorSection
import com.ilfforever.fujisync.ui.editor.IsoStepperControl
import com.ilfforever.fujisync.ui.editor.OptionalFieldHeader
import com.ilfforever.fujisync.ui.editor.SensorGenCheckboxes
import com.ilfforever.fujisync.ui.editor.ThirdStepControl
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim

/** The optional Shooting section: recommended ISO range, exposure comp range and sensors. */
@Composable
internal fun EditorShootingSettings(
    isoMin: Int?,
    isoMax: Int?,
    onIsoMinChange: (Int?) -> Unit,
    onIsoMaxChange: (Int?) -> Unit,
    exposureCompMin: Float?,
    exposureCompMax: Float?,
    onExposureCompMinChange: (Float?) -> Unit,
    onExposureCompMaxChange: (Float?) -> Unit,
    sensorGens: List<Int>,
    onSensorGensChange: (List<Int>) -> Unit,
) {
    EditorSection("Shooting", optional = true) {
        OptionalFieldHeader(label = "Recommended ISO", icon = IconISO, isSet = isoMin != null || isoMax != null) { onIsoMinChange(null); onIsoMaxChange(null) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IsoStepperControl(value = isoMin, modifier = Modifier.weight(1f)) { onIsoMinChange(it) }
            Text(
                text = when {
                    isoMin != null && isoMax == null -> "or more"
                    isoMin == null && isoMax != null -> "or less"
                    else -> "to"
                },
                fontFamily = SansFamily,
                fontSize = 13.sp,
                color = TextDim,
                modifier = Modifier.padding(start = 8.dp),
            )
            IsoStepperControl(value = isoMax, modifier = Modifier.weight(1f)) { onIsoMaxChange(it) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Border))
        OptionalFieldHeader(label = "Exposure comp", icon = IconExposureComp, isSet = exposureCompMin != null || exposureCompMax != null) { onExposureCompMinChange(null); onExposureCompMaxChange(null) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ThirdStepControl(exposureCompMin ?: 0f, -5f, 5f, modifier = Modifier.weight(1f)) { onExposureCompMinChange(it) }
            Text(
                text = when {
                    exposureCompMin != null && exposureCompMax == null -> "or more"
                    exposureCompMin == null && exposureCompMax != null -> "or less"
                    else -> "to"
                },
                fontFamily = SansFamily,
                fontSize = 13.sp,
                color = TextDim,
                modifier = Modifier.padding(start = 8.dp),
            )
            ThirdStepControl(exposureCompMax ?: 0f, -5f, 5f, modifier = Modifier.weight(1f)) { onExposureCompMaxChange(it) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Border))
        OptionalFieldHeader(label = "Sensors", icon = IconCamera, isSet = sensorGens.isNotEmpty()) { onSensorGensChange(emptyList()) }
        SensorGenCheckboxes(selected = sensorGens) { onSensorGensChange(it) }
    }
}
