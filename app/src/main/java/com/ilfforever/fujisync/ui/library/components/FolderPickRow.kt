package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.IconFolder
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** What sits at the right end of a [FolderPickRow]. */
internal enum class FolderRowEnd { Chevron, Checked, Unchecked, Nothing }

/**
 * One folder in a folder popup: a folder icon, the name, how many recipes it holds, and a
 * chevron (tap to pick) or a check box (tap to toggle). Pass [count] as null to hide it,
 * and [showIcon] false for a plain action row such as "Take out of every folder".
 */
@Composable
internal fun FolderPickRow(
    name: String,
    count: Int?,
    end: FolderRowEnd,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    divider: Boolean = false,
    showIcon: Boolean = true,
) {
    val checkable = end == FolderRowEnd.Checked || end == FolderRowEnd.Unchecked
    val checked = end == FolderRowEnd.Checked
    Column(modifier = modifier.fillMaxWidth()) {
        if (divider) {
            Box(Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(1.dp).background(Border))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = if (checkable) Role.Checkbox else Role.Button, onClick = onClick)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showIcon) {
                Icon(IconFolder, contentDescription = null, tint = if (checked) Gold else TextMuted, modifier = Modifier.size(18.dp))
            } else {
                Spacer(Modifier.size(18.dp))
            }
            Text(
                text = name,
                fontFamily = SansFamily,
                fontSize = 15.sp,
                color = if (showIcon) TextPrimary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (count != null) {
                Text(text = "$count", fontFamily = SansFamily, fontSize = 12.sp, color = TextDim)
            }
            when (end) {
                FolderRowEnd.Chevron -> Icon(IconChevronRight, contentDescription = null, tint = TextDim, modifier = Modifier.size(16.dp))
                FolderRowEnd.Checked, FolderRowEnd.Unchecked -> FolderCheckBox(checked)
                FolderRowEnd.Nothing -> Unit
            }
        }
    }
}

@Composable
private fun FolderCheckBox(checked: Boolean) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(shape)
            .then(if (checked) Modifier.background(Gold) else Modifier.border(1.5.dp, TextDim, shape)),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) Icon(IconCheck, contentDescription = null, tint = Bg, modifier = Modifier.size(16.dp))
    }
}
