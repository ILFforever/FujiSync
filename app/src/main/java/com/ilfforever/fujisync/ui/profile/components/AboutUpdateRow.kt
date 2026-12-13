package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.UpdateUiState
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim

/** About's Updates row: where the update check stands, with Check again or Install on the right. */
@Composable
internal fun AboutUpdateRow(
    update: UpdateUiState,
    onCheckForUpdates: () -> Unit,
    onInstallUpdate: () -> Unit,
) {
    val busy = update.checking || update.downloading
    val installable = update.updateAvailable || update.downloaded
    AboutRow(
        title = "Updates",
        subtitle = updateStatusText(update),
        trailing = {
            Text(
                text = updateActionLabel(update),
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = if (busy) TextDim else Gold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !busy, onClick = if (installable) onInstallUpdate else onCheckForUpdates)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            )
        },
    )
}

private fun updateStatusText(update: UpdateUiState): String =
    when {
        update.checking -> "Checking GitHub for a newer version"
        update.downloading -> update.message ?: "Downloading the update"
        update.error != null -> update.error
        update.installPermissionRequired -> update.message ?: "Android needs your permission to install it"
        update.updateAvailable -> update.message ?: "Version ${update.latestVersion.orEmpty()} is ready"
        update.message != null -> update.message
        else -> "Updates come from GitHub releases"
    }

private fun updateActionLabel(update: UpdateUiState): String =
    when {
        update.checking -> "Checking"
        update.downloading -> "Downloading"
        update.updateAvailable || update.downloaded -> "Install"
        update.latestVersion != null || update.message != null || update.error != null -> "Check again"
        else -> "Check now"
    }
