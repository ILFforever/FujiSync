package com.ilfforever.fujisync.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.BackupUiState
import com.ilfforever.fujisync.ui.components.GoldButton
import com.ilfforever.fujisync.ui.profile.components.BackupRestoreRow
import com.ilfforever.fujisync.ui.profile.components.BackupStatsCard
import com.ilfforever.fujisync.ui.profile.components.ProfileGroupLabel
import com.ilfforever.fujisync.ui.profile.components.ProfileInsetDivider
import com.ilfforever.fujisync.ui.profile.components.ProfilePanel
import com.ilfforever.fujisync.ui.profile.components.ProfileSubPage
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

@Composable
internal fun BackupRestoreScreen(
    backup: BackupUiState,
    recipeCount: Int,
    photoCount: Int,
    cameraCount: Int,
    onExportBackup: () -> Unit,
    onImportBackupMerge: () -> Unit,
    onImportBackupReplace: () -> Unit,
    onDismissBackupMessage: () -> Unit,
    onBack: () -> Unit,
) {
    val busy = backup.exporting || backup.importing

    ProfileSubPage(title = "Backup and restore", onBack = onBack) {
        Text(
            text = "Keep a copy of your library somewhere safe, or move it to a new phone.",
            fontFamily = SansFamily,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp),
        )

        ProfileGroupLabel("Save a copy")
        BackupStatsCard(
            recipeCount = recipeCount,
            photoCount = photoCount,
            cameraCount = cameraCount,
            caption = "Saves one file with your recipes, photos and settings",
        ) {
            GoldButton(
                label = if (backup.exporting) "Exporting…" else "Export backup",
                onClick = onExportBackup,
                enabled = !busy,
                busy = backup.exporting,
            )
        }

        if (backup.exporting && backup.exportTotal > 0) {
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PanelLow)
                    .padding(16.dp),
            ) {
                Text(
                    text = "Packing ${backup.exportTotal - 1} photos…",
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    color = TextMuted,
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { backup.exportProgress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = Gold,
                    trackColor = Border,
                )
            }
        }

        ProfileGroupLabel("Bring a backup in")
        ProfilePanel {
            BackupRestoreRow(
                title = if (backup.importing) "Importing…" else "Add to my library",
                detail = "Keeps what you have and adds anything new from the file",
                enabled = !busy,
                onClick = onImportBackupMerge,
            )
            ProfileInsetDivider()
            BackupRestoreRow(
                title = if (backup.importing) "Importing…" else "Replace my library",
                detail = "Deletes what's on this phone first, then loads the file",
                enabled = !busy,
                destructive = true,
                onClick = onImportBackupReplace,
            )
        }
    }
}
