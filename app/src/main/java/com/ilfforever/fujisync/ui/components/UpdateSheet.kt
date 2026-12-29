package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.BuildConfig
import com.ilfforever.fujisync.ui.UpdateUiState
import com.ilfforever.fujisync.ui.theme.Danger
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim

/**
 * Shown at start when a newer GitHub release is found. [onUpdate] starts the same download
 * and install as the About page; [onDismiss] puts it off. The sheet stays open while it
 * checks or downloads, and can't be closed until that ends. One line under the notes says
 * what happens next, or shows the error or the install permission message when there is one.
 */
@Composable
fun UpdateSheet(
    update: UpdateUiState,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val busy = update.checking || update.downloading
    val version = update.latestVersion?.trim()?.removePrefix("v")?.takeIf { it.isNotBlank() }
    val releaseName = update.releaseName?.trim()?.takeIf { it.isNotBlank() && (version == null || !it.contains(version)) }
    val youHave = "You have ${BuildConfig.VERSION_NAME}"
    val notes = update.releaseNotes?.trim().orEmpty()

    PopupSheet(
        label = "Update available",
        title = version?.let { "FujiSync $it" } ?: "A new version of FujiSync",
        line = releaseName?.let { "$it. $youHave" } ?: youHave,
        dismissible = !busy,
        onDismiss = onDismiss,
    ) { sheet ->
        if (notes.isNotEmpty()) {
            Text(
                text = "What's new",
                fontFamily = SansFamily,
                fontSize = 12.sp,
                color = TextDim,
                modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 8.dp),
            )
            ReleaseNotes(notes)
        }
        UpdateLine(update, Modifier.padding(top = if (notes.isNotEmpty()) 12.dp else 18.dp))
        Spacer(Modifier.height(20.dp))
        PrimaryCTA(label = updateButtonLabel(update), onClick = onUpdate, busy = busy, enabled = !busy)
        if (!busy) {
            SheetTextButton(label = "Later", onClick = { sheet.dismiss() }, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun UpdateLine(update: UpdateUiState, modifier: Modifier) {
    val error = update.error?.takeIf { it.isNotBlank() }
    when {
        update.installPermissionRequired -> SheetNote(
            text = update.message ?: "Allow FujiSync to install apps, then tap the button again.",
            modifier = modifier,
        )
        error != null -> Text(
            text = error,
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = Danger,
            modifier = modifier.padding(horizontal = 4.dp),
        )
        else -> SheetNote(
            text = "It downloads from GitHub and Android asks you to confirm the install.",
            modifier = modifier,
        )
    }
}

private fun updateButtonLabel(update: UpdateUiState): String = when {
    update.checking -> "Checking"
    update.downloading -> "Downloading"
    update.installPermissionRequired -> "Allow installs"
    update.error != null -> "Try again"
    else -> "Update now"
}
