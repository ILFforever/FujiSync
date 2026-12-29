package com.ilfforever.fujisync.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * Firmware and battery, shown just before a write.
 *
 * Battery earns the accent only when it is low enough to matter: a write interrupted part-way
 * leaves a slot holding half of one recipe and half of another.
 */
@Composable
internal fun CameraVitals(firmware: String, battery: String) {
    val fw = firmware.trim().takeIf { it.isNotBlank() && it != "—" }
    val level = battery.trim().takeIf { it.isNotBlank() && it != "—" }
    if (fw == null && level == null) return

    val percent = level?.removeSuffix("%")?.toIntOrNull()
    val lowBattery = percent != null && percent <= LOW_BATTERY_PERCENT

    Row(
        modifier = Modifier.padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (fw != null) {
            Text(text = "Firmware $fw", fontFamily = SansFamily, fontSize = 13.sp, color = TextMuted)
        }
        if (level != null) {
            Text(
                text = "Battery $level",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                color = if (lowBattery) Gold else TextMuted,
            )
        }
    }
}

private const val LOW_BATTERY_PERCENT = 20
