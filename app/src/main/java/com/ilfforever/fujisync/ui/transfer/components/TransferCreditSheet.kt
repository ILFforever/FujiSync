package com.ilfforever.fujisync.ui.transfer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconProfile
import com.ilfforever.fujisync.ui.components.IconShare
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SheetPanel
import com.ilfforever.fujisync.ui.components.SheetPanelDivider
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The one-time note shown the first time the Transfer tab opens: keep the maker's name on a
 * recipe and respect makers who ask that theirs stay private. Closing it in any way persists
 * [com.ilfforever.fujisync.ui.model.AppSettings.creditNoticeSeen], so it never returns.
 */
@Composable
internal fun TransferCreditSheet(onDismiss: () -> Unit) {
    PopupSheet(
        label = "Before you share",
        title = "Credit the maker",
        line = "Recipes are someone's work.",
        onDismiss = onDismiss,
    ) { sheet ->
        Spacer(Modifier.height(16.dp))
        SheetPanel {
            CreditLine(
                icon = IconProfile,
                title = "Keep the maker's name",
                text = "If you didn't make a recipe, leave its maker on it when you save or share it.",
            )
            SheetPanelDivider()
            CreditLine(
                icon = IconShare,
                title = "Respect their wishes",
                text = "Some makers ask that their recipes aren't passed around. Please keep those to yourself.",
            )
        }
        Spacer(Modifier.height(16.dp))
        PrimaryCTA(label = "Got it", onClick = { sheet.dismiss() })
    }
}

@Composable
private fun CreditLine(icon: ImageVector, title: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.padding(top = 1.dp).size(18.dp))
        Column {
            Text(text = title, fontFamily = SansFamily, fontSize = 15.sp, color = TextPrimary)
            Text(
                text = text,
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextMuted,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
