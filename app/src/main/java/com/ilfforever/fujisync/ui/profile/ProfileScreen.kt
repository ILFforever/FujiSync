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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.BuildConfig
import com.ilfforever.fujisync.ui.adaptive.LocalInDetailPane
import com.ilfforever.fujisync.ui.adaptive.LocalWindowWidthClass
import com.ilfforever.fujisync.ui.adaptive.WideContentWidth
import com.ilfforever.fujisync.ui.profile.components.ProfileMenu
import com.ilfforever.fujisync.ui.theme.Border
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import com.ilfforever.fujisync.ui.adaptive.tabletContentWidth
import com.ilfforever.fujisync.ui.DisclaimerScreen
import com.ilfforever.fujisync.ui.BackupUiState
import com.ilfforever.fujisync.ui.UpdateUiState
import com.ilfforever.fujisync.ui.profile.components.pickProfileCamera
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.AppSettings
import com.ilfforever.fujisync.ui.model.ThemeMode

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
    onOpenUsbReadWriteBench: () -> Unit = {},
    onOpenWriteDelayBench: () -> Unit = {},
    onOpenNameBench: () -> Unit = {},
    onOpenReadSlotsBench: () -> Unit = {},
    onOpenDrPriorityBench: () -> Unit = {},
    onOpenHapticBench: () -> Unit = {},
    onOpenPtpLog: () -> Unit = {},
    onOpenAppLog: () -> Unit = {},
    onOpenNewPathsProbe: () -> Unit = {},
    onOpenLiveSettingsBench: () -> Unit = {},
    onOpenImageTransferProbe: () -> Unit = {},
    onOpenCapabilityBench: () -> Unit = {},
    onOpenMonoToneBench: () -> Unit = {},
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

    // Wide tablets show the menu and one sub-page side by side, so a page is always open.
    val wide = LocalWindowWidthClass.current.supportsTwoPane
    val anyOpen = settingsOpen || aboutOpen || myCamerasOpen || backupOpen || devToolsOpen || supportOpen

    /** Opens one sub-page and closes the rest, so only one ever fills the pane. */
    fun openOnly(page: () -> Unit) {
        haptic()
        settingsOpen = false; aboutOpen = false; myCamerasOpen = false
        backupOpen = false; devToolsOpen = false; supportOpen = false
        page()
    }

    LaunchedEffect(wide, anyOpen) {
        if (wide && !anyOpen) settingsOpen = true
    }

    // Back closes a sub-page on phones; beside the menu there's nothing to go back to.
    overlayStackOf(
        OverlayLayer(!wide && settingsOpen) { settingsOpen = false },
        OverlayLayer(!wide && aboutOpen) { aboutOpen = false },
        OverlayLayer(!wide && myCamerasOpen) { myCamerasOpen = false },
        OverlayLayer(!wide && backupOpen) { backupOpen = false },
        OverlayLayer(!wide && devToolsOpen) { devToolsOpen = false },
        OverlayLayer(!wide && supportOpen) { supportOpen = false },
    ).OverlayBackHandler()

    Box(modifier = if (wide) Modifier.fillMaxSize() else Modifier.fillMaxSize().tabletContentWidth(WideContentWidth)) {
        val menu: @Composable (Modifier) -> Unit = { modifier ->
            ProfileMenu(
                camera = pickProfileCamera(
                    labels = cameraLabels,
                    models = cameraModels,
                    firmwares = cameraFirmwares,
                    activeSerial = activeCameraSerial,
                    activeModel = activeCameraModel,
                    activeFirmware = activeCameraFirmware,
                    connected = cameraConnected,
                ),
                savedCameraCount = cameraLabels.size,
                showDevTools = BuildConfig.DEV_TOOLS_ENABLED && settings.developerToolsEnabled,
                onOpenCameras = { openOnly { myCamerasOpen = true } },
                onShutterCheck = { haptic(); onShutterCheck() },
                onSmartRef = { haptic(); onSmartRef() },
                onOpenSettings = { openOnly { settingsOpen = true } },
                onOpenBackup = { openOnly { backupOpen = true } },
                onOpenAbout = { openOnly { aboutOpen = true } },
                onOpenDevTools = { openOnly { devToolsOpen = true } },
                onOpenSupport = { openOnly { supportOpen = true } },
                modifier = modifier,
            )
        }

        val subPages: @Composable () -> Unit = {
            Box(modifier = Modifier.fillMaxSize()) {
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
                        onOpenUsbReadWriteBench = onOpenUsbReadWriteBench,
                        onOpenWriteDelayBench = onOpenWriteDelayBench,
                        onOpenNameBench = onOpenNameBench,
                        onOpenReadSlotsBench = onOpenReadSlotsBench,
                        onOpenDrPriorityBench = onOpenDrPriorityBench,
                        onOpenHapticBench = onOpenHapticBench,
                        onOpenPtpLog = onOpenPtpLog,
                        onOpenAppLog = onOpenAppLog,
                        onOpenNewPathsProbe = onOpenNewPathsProbe,
                        onOpenLiveSettingsBench = onOpenLiveSettingsBench,
                        onOpenImageTransferProbe = onOpenImageTransferProbe,
                        onOpenCapabilityBench = onOpenCapabilityBench,
                        onOpenMonoToneBench = onOpenMonoToneBench,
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

        if (wide) {
            Row(modifier = Modifier.fillMaxSize()) {
                menu(Modifier.width(ProfileMenuWidth))
                Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Border))
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    CompositionLocalProvider(LocalInDetailPane provides true) { subPages() }
                }
            }
        } else {
            menu(Modifier)
            subPages()
        }
    }
}

private val ProfileMenuWidth = 400.dp
