package com.ilfforever.fujisync.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconImage
import com.ilfforever.fujisync.ui.components.PanelButton
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SheetNote
import com.ilfforever.fujisync.ui.components.SheetPanel
import com.ilfforever.fujisync.ui.components.SheetPanelDivider
import com.ilfforever.fujisync.ui.components.SheetStatRow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The shutter count read from a photo: the number large, the usual rating beside it, and a
 * way to read another photo. [onReadAnother] runs once the popup has slid away, after
 * [onDismiss].
 */
@Composable
internal fun ShutterCountSheet(
    count: Int,
    onReadAnother: () -> Unit,
    onDismiss: () -> Unit,
) {
    var again by remember { mutableStateOf(false) }

    PopupSheet(
        label = "Shutter count",
        onDismiss = {
            onDismiss()
            if (again) onReadAnother()
        },
    ) { sheet ->
        SheetPanel(modifier = Modifier.padding(top = 18.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 14.dp, bottom = 12.dp)) {
                Text(
                    text = java.text.NumberFormat.getIntegerInstance().format(count),
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 44.sp,
                    lineHeight = 50.sp,
                    letterSpacing = (-1).sp,
                    color = TextPrimary,
                )
                Text(
                    text = "shutter actuations",
                    fontFamily = SansFamily,
                    fontSize = 14.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            SheetPanelDivider()
            SheetStatRow(label = "Typical rating", value = "150,000 or more")
        }
        SheetNote(text = "Read from the photo you picked.", modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(16.dp))
        PanelButton(
            label = "Read another photo",
            icon = IconImage,
            onClick = {
                if (!again) {
                    again = true
                    sheet.dismiss()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        PrimaryCTA(label = "Done", onClick = { sheet.dismiss() })
    }
}
