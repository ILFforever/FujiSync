package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.BuildConfig
import com.ilfforever.fujisync.ui.components.IconCoffee
import com.ilfforever.fujisync.ui.components.IconDatabase
import com.ilfforever.fujisync.ui.components.IconInfo
import com.ilfforever.fujisync.ui.components.IconSettings
import com.ilfforever.fujisync.ui.components.IconTool
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.components.Wordmark
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The Profile page itself: title, the lead camera, the two tools and the App rows. Each
 * row opens a sub-page; on a wide tablet that page sits beside this menu instead of over it.
 */
@Composable
internal fun ProfileMenu(
    camera: ProfileCameraUi?,
    savedCameraCount: Int,
    showDevTools: Boolean,
    onOpenCameras: () -> Unit,
    onShutterCheck: () -> Unit,
    onSmartRef: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenDevTools: () -> Unit,
    onOpenSupport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Bg)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.height(28.dp), contentAlignment = Alignment.CenterStart) {
                Wordmark()
            }
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 4.dp, bottom = 14.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "Profile",
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-0.8).sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                ManageCamerasLink(
                    savedCount = savedCameraCount,
                    onClick = onOpenCameras,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
            }

            ProfileCameraSection(
                camera = camera,
                onManage = onOpenCameras,
            )

            // ── Tools ──────────────────────────────────────────────────
            SectionLabel(text = "Tools", modifier = Modifier.padding(start = 4.dp, top = 22.dp, bottom = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ShutterCountTile(onClick = onShutterCheck, modifier = Modifier.weight(1f))
                SmartReferenceTile(onClick = onSmartRef, modifier = Modifier.weight(1f))
            }

            // ── App ────────────────────────────────────────────────────
            SectionLabel(text = "App", modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 10.dp))
            ProfilePanel {
                ProfileIconRow(icon = IconSettings, title = "Settings", onClick = onOpenSettings)
                ProfileIconRow(
                    icon = IconDatabase,
                    title = "Backup and restore",
                    hint = "Library and photos",
                    onClick = onOpenBackup,
                    showDivider = true,
                )
                ProfileIconRow(
                    icon = IconInfo,
                    title = "About",
                    value = BuildConfig.VERSION_NAME,
                    onClick = onOpenAbout,
                    showDivider = true,
                )
                if (showDevTools) {
                    ProfileIconRow(
                        icon = IconTool,
                        title = "Developer tools",
                        onClick = onOpenDevTools,
                        showDivider = true,
                    )
                }
            }

            // Play builds drop the Buy Me a Coffee link, so the row is gated the same way.
            if (BuildConfig.SUPPORT_LINK_ENABLED) {
                Spacer(Modifier.height(10.dp))
                ProfileOutlinedRow(
                    icon = IconCoffee,
                    title = "Support the developer",
                    hint = "FujiSync is free and always will be",
                    onClick = onOpenSupport,
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
