package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.FujiSwitch
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val RowHeight = 48.dp

/**
 * A label on the left and a few short choices on the right as plain words. The one in use is
 * gold; tapping another picks it. When the choices are wider than the row, they scroll sideways.
 */
@Composable
internal fun <T> ToolChoiceRow(label: String, options: List<T>, selected: T, name: (T) -> String, onSelect: (T) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(RowHeight).padding(start = 16.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary, maxLines = 1, modifier = Modifier.padding(end = 12.dp))
        Spacer(Modifier.weight(1f))
        Row(modifier = Modifier.fillMaxHeight().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
            ChoiceWords(options, selected, name, onSelect)
        }
    }
}

@Composable
private fun <T> ChoiceWords(options: List<T>, selected: T, name: (T) -> String, onSelect: (T) -> Unit) {
    options.forEach { option ->
        val on = option == selected
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(option) })
                .padding(horizontal = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name(option),
                fontFamily = SansFamily,
                fontWeight = if (on) FontWeight.Medium else FontWeight.Normal,
                fontSize = 14.sp,
                color = if (on) Gold else TextMuted,
            )
        }
    }
}

/** An on/off tool, with the whole row as the tap target. */
@Composable
internal fun ToolSwitchRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(RowHeight)
            .toggleable(value = checked, role = Role.Switch, onValueChange = { onToggle() })
            .padding(start = 16.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        FujiSwitch(checked = checked)
    }
}

/**
 * A row that picks one item from a list, such as a LUT, with a gold check when it is in use.
 * [action] is an optional word on the right, such as Remove.
 */
@Composable
internal fun ToolPickRow(
    label: String,
    checked: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    action: String? = null,
    onAction: () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(RowHeight).clickable(onClick = onClick).padding(start = 16.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.padding(end = 10.dp).size(16.dp))
        Text(
            text = label,
            fontFamily = SansFamily,
            fontWeight = if (checked) FontWeight.Medium else FontWeight.Normal,
            fontSize = 15.sp,
            color = TextPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (action != null) {
            Text(
                text = action,
                fontFamily = SansFamily,
                fontSize = 14.sp,
                color = TextDim,
                modifier = Modifier.clickable(onClick = onAction).padding(horizontal = 8.dp, vertical = 12.dp),
            )
        }
        Box(modifier = Modifier.padding(start = 4.dp).size(16.dp), contentAlignment = Alignment.Center) {
            if (checked) Icon(IconCheck, contentDescription = "In use", tint = Gold, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
internal fun ToolDivider() {
    Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp).height(1.dp).background(Border))
}
