package com.ilfforever.fujisync.ui.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.model.DuplicateMatchKind
import com.ilfforever.fujisync.ui.model.SaveAllReport
import com.ilfforever.fujisync.ui.model.SaveAllSkipped
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** What Save all did: how many recipes went into the library and which were skipped, and why. */
@Composable
fun SaveAllReportSheet(
    report: SaveAllReport,
    onDismiss: () -> Unit,
) {
    val skipped = report.skipped.size
    PopupSheet(
        label = "Saved to library",
        onDismiss = onDismiss,
        title = when (report.saved) {
            0 -> "Nothing new to save"
            1 -> "1 recipe saved"
            else -> "${report.saved} recipes saved"
        },
        line = when (skipped) {
            0 -> null
            1 -> "1 was already in your library."
            else -> "$skipped were already in your library."
        },
    ) { sheet ->
        if (report.skipped.isNotEmpty()) {
            SectionLabel(text = "Skipped", modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PanelLow)
                    .padding(vertical = 4.dp),
            ) {
                report.skipped.forEach { SkippedRow(it) }
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryCTA(label = "Done", onClick = { sheet.dismiss() })
    }
}

@Composable
private fun SkippedRow(item: SaveAllSkipped) {
    val reason = when (item.matchKind) {
        DuplicateMatchKind.ExactSettings -> "Same settings as"
        DuplicateMatchKind.SameName -> "Same name as"
        DuplicateMatchKind.Similar -> "Close to"
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = item.slot,
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = Gold,
            modifier = Modifier.width(24.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                fontFamily = SansFamily,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$reason ${item.matchedName} in your library",
                fontFamily = SansFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = TextDim,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
