package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.ControlBg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** The groups of the Monitor settings panel, in the order the switcher shows them. */
enum class MonitorSettingsGroup(val label: String) {
    Tools("Tools"),
    Picture("Picture"),
    Shooting("Shooting"),
    Copying("Copying"),
    Details("Details"),
}

/** A labelled block of rows on a lifted panel, as used across the settings groups. */
@Composable
internal fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    SectionLabel(text = title, modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp))
    Column(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(ControlBg), content = content)
}

/** A short line of explanation under a section. */
@Composable
internal fun SettingsNote(text: String, color: Color = TextMuted) {
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = color,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
    )
}

/** A label on the left and a value on the right. With [action], a gold word that does something. */
@Composable
internal fun SettingsInfoRow(label: String, value: String?, action: String? = null, onAction: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .then(if (action != null) Modifier.clickable(onClickLabel = action, onClick = onAction) else Modifier)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        Text(
            text = action ?: value ?: "Waiting",
            fontFamily = SansFamily,
            fontSize = 14.sp,
            color = when {
                action != null -> Gold
                value != null -> TextMuted
                else -> TextDim
            },
        )
    }
}
