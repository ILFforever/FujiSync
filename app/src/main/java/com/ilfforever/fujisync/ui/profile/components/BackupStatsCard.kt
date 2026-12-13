package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * Backup's "Save a copy" card: what a backup would hold (recipes, photos, cameras), the
 * export button, and a line on what the file contains. [action] is the button slot.
 */
@Composable
internal fun BackupStatsCard(
    recipeCount: Int,
    photoCount: Int,
    cameraCount: Int,
    caption: String,
    action: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .padding(16.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            StatCell(recipeCount, "Recipes", first = true)
            StatCell(photoCount, "Photos")
            StatCell(cameraCount, "Cameras")
        }
        Spacer(Modifier.height(16.dp))
        action()
        Spacer(Modifier.height(10.dp))
        Text(
            text = caption,
            fontFamily = SansFamily,
            fontSize = 12.sp,
            color = TextDim,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun RowScope.StatCell(count: Int, label: String, first: Boolean = false) {
    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        if (!first) Box(modifier = Modifier.width(1.dp).height(36.dp).background(Border))
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = count.toString(), fontFamily = SansFamily, fontSize = 22.sp, lineHeight = 26.sp, color = TextPrimary)
            Text(text = label, fontFamily = SansFamily, fontSize = 12.sp, color = TextMuted)
        }
    }
}
