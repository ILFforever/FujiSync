package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.LibraryGroupUiModel
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The folders line on a recipe card while organizing: which folders it sits in. A tap
 * calls [onOpen], which shows the folders popup for this recipe over the library.
 */
@Composable
internal fun GroupAssignmentRow(
    recipe: LibraryRecipeUiModel,
    groups: List<LibraryGroupUiModel>,
    onOpen: () -> Unit,
) {
    val summary = groups
        .filter { it.id in recipe.groupIds }
        .joinToString(" / ") { it.name.uppercase() }
        .ifBlank { "NO FOLDER" }
    val context = LocalContext.current
    val view = LocalView.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PanelGroupBg)
            .border(1.dp, Border, RoundedCornerShape(12.dp))
            .clickable {
                FujiHaptics.perform(context, view, FujiHapticEffect.SheetOpen)
                onOpen()
            }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "FOLDERS", fontFamily = MonoFamily, fontSize = 10.sp, letterSpacing = 1.4.sp, color = TextDim)
        Text(
            text = summary,
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = "EDIT",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.5.sp,
            letterSpacing = 1.3.sp,
            color = Gold,
        )
    }

}
