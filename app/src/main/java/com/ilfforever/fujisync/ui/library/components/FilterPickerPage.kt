package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.BackChevron
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** One choice in a filter picker. A null [value] means the filter is off ("Any"). */
internal data class FilterOption(val value: String?, val label: String, val detail: String? = null)

/** The second page of the filter sheet: one filter's choices, with Any first. */
@Composable
internal fun FilterPickerPage(
    title: String,
    options: List<FilterOption>,
    selectedValue: String?,
    onPick: (String?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(modifier = Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
            BackChevron(onClick = onBack, modifier = Modifier.clip(RoundedCornerShape(8.dp)))
            Text(text = title, fontFamily = SansFamily, fontSize = 20.sp, color = TextPrimary)
        }
        Spacer(Modifier.height(12.dp))
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            FilterRowGroup(
                rows = options.map { option ->
                    @Composable {
                        FilterChoiceRow(
                            label = option.label,
                            selected = option.value == selectedValue,
                            detail = option.detail,
                            onClick = { onPick(option.value) },
                        )
                    }
                },
            )
        }
    }
}
