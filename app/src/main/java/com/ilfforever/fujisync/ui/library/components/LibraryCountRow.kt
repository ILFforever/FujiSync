package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconClose
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The recipe count with the folder and Edit buttons, kept in their original style.
 * While recipes are picked it turns into the selection header: close, count, Select all.
 */
@Composable
internal fun LibraryCountRow(
    countLabel: String,
    selectedCount: Int,
    groupedView: Boolean,
    organizing: Boolean,
    openGroup: String?,
    onToggleGroupedView: () -> Unit,
    onModeClick: () -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
) {
    val selecting = selectedCount > 0
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (selecting) 8.dp else 20.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selecting) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClickLabel = "Stop selecting", onClick = onClearSelection),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(IconClose, contentDescription = "Stop selecting", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "$selectedCount selected",
                        fontFamily = SansFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = TextPrimary,
                    )
                }
                Text(
                    text = "Select all",
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Gold,
                    modifier = Modifier
                        .clickable(onClick = onSelectAll)
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                )
            } else {
                Text(
                    text = countLabel,
                    fontFamily = MonoFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = TextMuted,
                )
                Row(
                    modifier = Modifier.padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LibraryGroupToggleButton(groupedView = groupedView, onClick = onToggleGroupedView)
                    LibraryModeButton(
                        groupedView = groupedView,
                        organizing = organizing,
                        openGroup = openGroup,
                        onClick = onModeClick,
                    )
                }
            }
        }
        BottomDivider()
    }
}
