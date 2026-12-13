package com.ilfforever.fujisync.ui.profile

import com.ilfforever.fujisync.ui.overlay.OverlayLayer
import com.ilfforever.fujisync.ui.overlay.BackHandler as OverlayBackHandler
import com.ilfforever.fujisync.ui.overlay.overlayStackOf
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.BuildConfig
import com.ilfforever.fujisync.ui.adaptive.WideContentWidth
import com.ilfforever.fujisync.ui.adaptive.tabletContentWidth
import com.ilfforever.fujisync.ui.DisclaimerScreen
import com.ilfforever.fujisync.ui.BackupUiState
import com.ilfforever.fujisync.ui.UpdateUiState
import com.ilfforever.fujisync.ui.components.IconCoffee
import com.ilfforever.fujisync.ui.components.IconDatabase
import com.ilfforever.fujisync.ui.components.IconInfo
import com.ilfforever.fujisync.ui.components.IconSettings
import com.ilfforever.fujisync.ui.components.IconTool
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.profile.components.ManageCamerasLink
import com.ilfforever.fujisync.ui.profile.components.ProfileCameraSection
import com.ilfforever.fujisync.ui.profile.components.ProfileIconRow
import com.ilfforever.fujisync.ui.profile.components.ProfileOutlinedRow
import com.ilfforever.fujisync.ui.profile.components.ProfilePanel
import com.ilfforever.fujisync.ui.profile.components.ShutterCountTile
import com.ilfforever.fujisync.ui.profile.components.SmartReferenceTile
import com.ilfforever.fujisync.ui.profile.components.pickProfileCamera
import com.ilfforever.fujisync.ui.components.Wordmark
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.AppSettings
import com.ilfforever.fujisync.ui.model.ThemeMode
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

@Composable
fun ProfileScreen(
    cameraLabels: Map<String, String> = emptyMap(),
    cameraModels: Map<String, String> = emptyMap(),
    cameraFirmwares: Map<String, String> = emptyMap(),
    activeCameraSerial: String = "",
    activeCameraModel: String = "",
    activeCameraFirmware: String = "",
    cameraConnected: Boolean = false,
    onRenameCameraLabel: (serial: String, name: String) -> Unit = { _, _ -> },
    onDeleteCamera: (serial: String) -> Unit = {},
    onResetCameraLabel: (serial: String) -> Unit = {},
    settings: AppSettings = AppSettings(),
    onToggleLibraryShowImages: () -> Unit = {},
    onToggleCardImageCount: () -> Unit = {},
    onToggleCompactLibraryCards: () -> Unit = {},
    onToggleDeveloperTools: () -> Unit = {},
    onToggleReferenceImageBlur: () -> Unit = {},
    onToggleFavoritesOnTop: () -> Unit = {},
    onToggleHaptics: () -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit = {},
    onOpenCameraImageTuner: () -> Unit = {},
    onLoadSampleLibrary: () -> Unit = {},
    onExploreDemo: () -> Unit = {},
    onOpenExifBench: () -> Unit = {},
    onOpenFxwSearchBench: () -> Unit = {},
    onOpenUsbReadWriteBench: () -> Unit = {},
    onOpenWriteDelayBench: () -> Unit = {},
    onOpenNameBench: () -> Unit = {},
    onOpenReadSlotsBench: () -> Unit = {},
    onOpenDrPriorityBench: () -> Unit = {},
    onOpenHapticBench: () -> Unit = {},
    onOpenPtpLog: () -> Unit = {},
    onOpenNewPathsProbe: () -> Unit = {},
    onOpenLiveSettingsBench: () -> Unit = {},
    onOpenImageTransferProbe: () -> Unit = {},
    onAddMockCamera: () -> Unit = {},
    onShowScanLog: () -> Unit = {},
    onSetPropertyWriteDelay: (Long) -> Unit = {},
    update: UpdateUiState = UpdateUiState(),
    onCheckForUpdates: () -> Unit = {},
    onInstallUpdate: () -> Unit = {},
    backup: BackupUiState = BackupUiState(),
    onExportBackup: () -> Unit = {},
    onImportBackupMerge: () -> Unit = {},
    onImportBackupReplace: () -> Unit = {},
    onDismissBackupMessage: () -> Unit = {},
    libraryRecipeCount: Int = 0,
    libraryPhotoCount: Int = 0,
    onShutterCheck: () -> Unit = {},
    onSmartRef: () -> Unit = {},
    onSetSmartRefSimilarityPct: (Int) -> Unit = {},
    onSetMaxReferenceImages: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    val view = LocalView.current
    fun haptic() = FujiHaptics.perform(context, view, FujiHapticEffect.SoftConfirm)

    var settingsOpen by remember { mutableStateOf(false) }
    var aboutOpen by remember { mutableStateOf(false) }
    var myCamerasOpen by remember { mutableStateOf(false) }
    var backupOpen by remember { mutableStateOf(false) }
    var devToolsOpen by remember { mutableStateOf(false) }
    var disclaimerOpen by remember { mutableStateOf(false) }
    var supportOpen by remember { mutableStateOf(false) }

    overlayStackOf(
        OverlayLayer(settingsOpen) { settingsOpen = false },
        OverlayLayer(aboutOpen) { aboutOpen = false },
        OverlayLayer(myCamerasOpen) { myCamerasOpen = false },
        OverlayLayer(backupOpen) { backupOpen = false },
        OverlayLayer(devToolsOpen) { devToolsOpen = false },
        OverlayLayer(supportOpen) { supportOpen = false },
    ).OverlayBackHandler()

    Box(modifier = Modifier.fillMaxSize().tabletContentWidth(WideContentWidth)) {
        Column(
            modifier = Modifier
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
                        savedCount = cameraLabels.size,
                        onClick = { haptic(); myCamerasOpen = true },
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }

                ProfileCameraSection(
                    camera = pickProfileCamera(
                        labels = cameraLabels,
                        models = cameraModels,
                        firmwares = cameraFirmwares,
                        activeSerial = activeCameraSerial,
                        activeModel = activeCameraModel,
                        activeFirmware = activeCameraFirmware,
                        connected = cameraConnected,
                    ),
                    onManage = { haptic(); myCamerasOpen = true },
                )

                // ── Tools ──────────────────────────────────────────────────
                SectionLabel(text = "Tools", modifier = Modifier.padding(start = 4.dp, top = 22.dp, bottom = 10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShutterCountTile(onClick = { haptic(); onShutterCheck() }, modifier = Modifier.weight(1f))
                    SmartReferenceTile(onClick = { haptic(); onSmartRef() }, modifier = Modifier.weight(1f))
                }

                // ── App ────────────────────────────────────────────────────
                SectionLabel(text = "App", modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 10.dp))
                ProfilePanel {
                    ProfileIconRow(icon = IconSettings, title = "Settings", onClick = { haptic(); settingsOpen = true })
                    ProfileIconRow(
                        icon = IconDatabase,
                        title = "Backup and restore",
                        hint = "Library and photos",
                        onClick = { haptic(); backupOpen = true },
                        showDivider = true,
                    )
                    ProfileIconRow(
                        icon = IconInfo,
                        title = "About",
                        value = BuildConfig.VERSION_NAME,
                        onClick = { haptic(); aboutOpen = true },
                        showDivider = true,
                    )
                    if (BuildConfig.DEV_TOOLS_ENABLED && settings.developerToolsEnabled) {
                        ProfileIconRow(
                            icon = IconTool,
                            title = "Developer tools",
                            onClick = { haptic(); devToolsOpen = true },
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
                        onClick = { haptic(); supportOpen = true },
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }

        AnimatedVisibility(
            visible = myCamerasOpen,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it },
            exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                   slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it },
        ) {
            MyCamerasScreen(
                cameraLabels = cameraLabels,
                cameraModels = cameraModels,
                cameraFirmwares = cameraFirmwares,
                activeCameraSerial = activeCameraSerial,
                activeCameraModel = activeCameraModel,
                activeCameraFirmware = activeCameraFirmware,
                cameraConnected = cameraConnected,
                onRenameCameraLabel = onRenameCameraLabel,
                onDeleteCamera = onDeleteCamera,
                onResetCameraLabel = onResetCameraLabel,
                onBack = { myCamerasOpen = false },
            )
        }

        AnimatedVisibility(
            visible = settingsOpen,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it },
            exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                   slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it },
        ) {
            SettingsScreen(
                settings = settings,
                onToggleLibraryShowImages = onToggleLibraryShowImages,
                onToggleCardImageCount = onToggleCardImageCount,
                onToggleCompactLibraryCards = onToggleCompactLibraryCards,
                onToggleDeveloperTools = onToggleDeveloperTools,
                onToggleReferenceImageBlur = onToggleReferenceImageBlur,
                onToggleFavoritesOnTop = onToggleFavoritesOnTop,
                onToggleHaptics = onToggleHaptics,
                onSetThemeMode = onSetThemeMode,
                onSetSmartRefSimilarityPct = onSetSmartRefSimilarityPct,
                onSetMaxReferenceImages = onSetMaxReferenceImages,
                onBack = { settingsOpen = false },
            )
        }

        AnimatedVisibility(
            visible = backupOpen,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it },
            exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                   slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it },
        ) {
            BackupRestoreScreen(
                backup = backup,
                recipeCount = libraryRecipeCount,
                photoCount = libraryPhotoCount,
                cameraCount = cameraLabels.size,
                onExportBackup = onExportBackup,
                onImportBackupMerge = onImportBackupMerge,
                onImportBackupReplace = onImportBackupReplace,
                onDismissBackupMessage = onDismissBackupMessage,
                onBack = { backupOpen = false },
            )
        }

        AnimatedVisibility(
            visible = aboutOpen,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it },
            exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                   slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it },
        ) {
            AboutScreen(
                update = update,
                onCheckForUpdates = onCheckForUpdates,
                onInstallUpdate = onInstallUpdate,
                onBack = { aboutOpen = false },
            )
        }

        // Gated so R8 can prove SupportScreen unreachable in play builds and drop the
        // Buy Me a Coffee URL from the binary entirely — not just from the UI.
        if (BuildConfig.SUPPORT_LINK_ENABLED) {
            AnimatedVisibility(
                visible = supportOpen,
                enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it },
                exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                       slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it },
            ) {
                SupportScreen(onBack = { supportOpen = false })
            }
        }

        AnimatedVisibility(
            visible = devToolsOpen,
            enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it },
            exit = fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                   slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it },
        ) {
            DevToolsScreen(
                onBack = { devToolsOpen = false },
                onOpenCameraImageTuner = onOpenCameraImageTuner,
                onLoadSampleLibrary = onLoadSampleLibrary,
                onExploreDemo = onExploreDemo,
                onOpenExifBench = onOpenExifBench,
                onOpenFxwSearchBench = onOpenFxwSearchBench,
                onOpenUsbReadWriteBench = onOpenUsbReadWriteBench,
                onOpenWriteDelayBench = onOpenWriteDelayBench,
                onOpenNameBench = onOpenNameBench,
                onOpenReadSlotsBench = onOpenReadSlotsBench,
                onOpenDrPriorityBench = onOpenDrPriorityBench,
                onOpenHapticBench = onOpenHapticBench,
                onOpenPtpLog = onOpenPtpLog,
                onOpenNewPathsProbe = onOpenNewPathsProbe,
                onOpenLiveSettingsBench = onOpenLiveSettingsBench,
                onOpenImageTransferProbe = onOpenImageTransferProbe,
                onAddMockCamera = onAddMockCamera,
                onShowScanLog = onShowScanLog,
                onShowDisclaimer = { disclaimerOpen = true },
                propertyWriteDelayMs = settings.propertyWriteDelayMs,
                onSetPropertyWriteDelay = onSetPropertyWriteDelay,
            )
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
