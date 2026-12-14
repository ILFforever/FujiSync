package com.ilfforever.fujisync.ui.profile

import androidx.compose.runtime.CompositionLocalProvider
import com.ilfforever.fujisync.ui.adaptive.LocalInDetailPane
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.BuildConfig
import com.ilfforever.fujisync.ui.DisclaimerScreen
import com.ilfforever.fujisync.ui.UpdateUiState
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.IconExternal
import com.ilfforever.fujisync.ui.profile.components.AboutRow
import com.ilfforever.fujisync.ui.profile.components.AboutUpdateRow
import com.ilfforever.fujisync.ui.profile.components.AboutWordmark
import com.ilfforever.fujisync.ui.profile.components.LicenseScreen
import com.ilfforever.fujisync.ui.profile.components.ProfileGroupLabel
import com.ilfforever.fujisync.ui.profile.components.ProfileInsetDivider
import com.ilfforever.fujisync.ui.profile.components.ProfilePanel
import com.ilfforever.fujisync.ui.profile.components.ProfileSubPage
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

private const val REPO_URL = "https://github.com/ILFforever/FujiSync"
private const val DEVELOPER_URL = "https://github.com/ILFforever"
private const val DEVELOPER = "ILFforever"

@Composable
fun AboutScreen(
    update: UpdateUiState = UpdateUiState(),
    onCheckForUpdates: () -> Unit = {},
    onInstallUpdate: () -> Unit = {},
    onBack: () -> Unit,
) {
    var licenseOpen by remember { mutableStateOf(false) }
    var disclaimerOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current

    fun openUrl(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ProfileSubPage(title = null, onBack = onBack) {
            AboutWordmark(modifier = Modifier.padding(start = 4.dp, top = 28.dp))
            Text(
                text = "Film simulation recipes for Fujifilm X-series cameras, read and written over a USB cable.",
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 4.dp, top = 16.dp).widthIn(max = 300.dp),
            )

            ProfileGroupLabel("This version")
            ProfilePanel {
                AboutRow(title = "Version", value = BuildConfig.VERSION_NAME)
                // Play builds leave updates to the store, so the row only shows where the app updates itself.
                if (BuildConfig.UPDATER_ENABLED) {
                    ProfileInsetDivider()
                    AboutUpdateRow(update = update, onCheckForUpdates = onCheckForUpdates, onInstallUpdate = onInstallUpdate)
                }
            }

            ProfileGroupLabel("Made by")
            ProfilePanel {
                AboutRow(title = DEVELOPER, subtitle = "Developer", trailingIcon = IconExternal, onClick = { openUrl(DEVELOPER_URL) })
                ProfileInsetDivider()
                AboutRow(title = "Source code", subtitle = "github.com/ILFforever/FujiSync", trailingIcon = IconExternal, onClick = { openUrl(REPO_URL) })
            }

            ProfileGroupLabel("Legal")
            ProfilePanel {
                AboutRow(title = "License", value = "MIT", trailingIcon = IconChevronRight, onClick = { licenseOpen = true })
                ProfileInsetDivider()
                AboutRow(title = "Disclaimer", trailingIcon = IconChevronRight, onClick = { disclaimerOpen = true })
            }
        }

        AnimatedVisibility(
            visible = licenseOpen,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it },
            exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                   slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it },
        ) {
            // The license opens over About, so it keeps its back arrow even in a tablet's pane.
            CompositionLocalProvider(LocalInDetailPane provides false) {
                LicenseScreen(onBack = { licenseOpen = false })
            }
        }

        AnimatedVisibility(
            visible = disclaimerOpen,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it },
            exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                   slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it },
        ) {
            DisclaimerScreen(
                onAccept = { disclaimerOpen = false },
                actionLabel = "Close",
            )
        }
    }
}
