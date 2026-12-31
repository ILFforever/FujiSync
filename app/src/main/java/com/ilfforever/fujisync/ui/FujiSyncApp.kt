package com.ilfforever.fujisync.ui

import com.ilfforever.fujisync.BuildConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.camera.CameraCardUiModel
import com.ilfforever.fujisync.ui.camera.CameraConnected
import com.ilfforever.fujisync.ui.camera.ConnectGuide
import com.ilfforever.fujisync.ui.components.AppHeader
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.LibraryRecipeSource
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.ThemeMode
import com.ilfforever.fujisync.ui.overlay.BackHandler
import com.ilfforever.fujisync.ui.overlay.OverlayLayer
import com.ilfforever.fujisync.ui.overlay.overlayStackOf
import com.ilfforever.fujisync.ui.adaptive.ListDetailRow
import com.ilfforever.fujisync.ui.adaptive.detailPaneStart
import com.ilfforever.fujisync.ui.adaptive.LocalWindowWidthClass
import com.ilfforever.fujisync.ui.adaptive.currentWindowWidthClass
import com.ilfforever.fujisync.ui.library.components.LibraryDetailPlaceholder
import com.ilfforever.fujisync.ui.library.LibraryTab
import com.ilfforever.fujisync.ui.profile.ProfileScreen
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.transfer.TransferScreen

@Composable
fun FujiSyncApp(
    state: FujiSyncUiState,
    onReconnect: () -> Unit,
    onScanErrorFaded: () -> Unit = {},
    onTabChange: (AppTab) -> Unit,
    onSelectSlot: (Int) -> Unit,
    onOpenDetail: (RecipeUiModel) -> Unit,
    onCloseDetail: () -> Unit,
    onOpenRecipeCreator: () -> Unit,
    onOpenRecipeEditor: (RecipeUiModel) -> Unit,
    onCloseRecipeEditor: () -> Unit,
    onSaveRecipeDraft: (RecipeUiModel) -> Unit,
    onWrite: () -> Unit,
    onSaveToLibrary: (LibraryRecipeSource) -> Unit,
    onAddReferenceImage: (RecipeUiModel) -> Unit,
    onRemoveReferenceImage: (RecipeUiModel, String) -> Unit,
    onReorderReferenceImages: (RecipeUiModel, Int, Int) -> Unit = { _, _, _ -> },
    onAddEditorReferenceImage: () -> Unit,
    onRemoveEditorReferenceImage: (String) -> Unit,
    onReorderEditorReferenceImages: (Int, Int) -> Unit = { _, _ -> },
    onDeleteLibraryRecipes: (Set<String>) -> Unit,
    onCloneLibraryRecipe: (RecipeUiModel) -> Unit,
    onAddLibraryGroupImage: (String) -> Unit,
    onOpenLibraryItem: (LibraryRecipeUiModel) -> Unit,
    onOpenCameraImageTuner: () -> Unit,
    onCloseCameraImageTuner: () -> Unit,
    onLoadSampleLibrary: () -> Unit,
    onDuplicateSaveAsNew: () -> Unit,
    onDuplicateUpdateExisting: (String) -> Unit,
    onDuplicateDismiss: () -> Unit,
    onExploreDemo: () -> Unit,
    onBackupSlots: (String) -> Unit,
    onRestoreSlots: () -> Unit,
    onDeleteSlotBackup: () -> Unit,
    onRenameSlotBackup: (String) -> Unit,
    onSelectSlotBackup: (String) -> Unit = {},
    onRearrangeCameraSlots: (List<RecipeUiModel>) -> Unit = {},
    onRearrangeValidationDismiss: () -> Unit = {},
    rearrangeDebugLog: String = "",
    onRenameCameraLabel: (String, String) -> Unit,
    onDeleteCamera: (String) -> Unit = {},
    onResetCameraLabel: (String) -> Unit = {},
    onToggleFavorite: (String) -> Unit,
    onToggleLibraryShowImages: () -> Unit,
    onToggleCardImageCount: () -> Unit = {},
    onToggleCompactLibraryCards: () -> Unit = {},
    onToggleDeveloperTools: () -> Unit = {},
    onToggleReferenceImageBlur: () -> Unit = {},
    onToggleFavoritesOnTop: () -> Unit = {},
    onToggleHaptics: () -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit = {},
    onSetSmartRefSimilarityPct: (Int) -> Unit = {},
    onSetMaxReferenceImages: (Int) -> Unit = {},
    onWriteLibraryRecipeToSlot: (String) -> Unit = {},
    onRetryWrite: () -> Unit = {},
    onDismissWrite: () -> Unit = {},
    onImportFromPhoto: () -> Unit = {},
    onExifImportErrorDismiss: () -> Unit = {},
    onImportFromScreenshot: () -> Unit = {},
    onOcrImportErrorDismiss: () -> Unit = {},
    onQrRecipeDetected: (RecipeUiModel) -> Unit = {},
    onImportQrFromImage: () -> Unit = {},
    onQrImportErrorDismiss: () -> Unit = {},
    onAddMockCamera: () -> Unit = {},
    onSaveAllToLibrary: (LibraryRecipeSource) -> Unit = {},
    onSaveAllReportDismiss: () -> Unit = {},
    onLoadCaptureLog: () -> Unit = {},
    onClearCaptureLog: () -> Unit = {},
    onSetPropertyWriteDelay: (Long) -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onInstallUpdate: () -> Unit = {},
    onDismissUpdateDialog: () -> Unit = {},
    onExportBackup: () -> Unit = {},
    onImportBackupMerge: () -> Unit = {},
    onImportBackupReplace: () -> Unit = {},
    onDismissBackupMessage: () -> Unit = {},
    onShutterCheck: () -> Unit = {},
    onShutterCheckDismiss: () -> Unit = {},
    onSmartRefChoosePhoto: () -> Unit = {},
    onSmartRefConfirm: () -> Unit = {},
    onSmartRefDismiss: () -> Unit = {},
    onSmartRefConfirmAndContinue: () -> Unit = {},
    onSmartRefDismissAndContinue: () -> Unit = {},
    onSmartRefCreateNew: () -> Unit = {},
    onComposeSet: (String, List<RecipeUiModel>) -> Unit = { _, _ -> },
    onCreditNoticeSeen: () -> Unit = {},
) {
    var showExifBench by remember { mutableStateOf(false) }
    var showUsbReadWriteBench by remember { mutableStateOf(false) }
    var showWriteDelayBench by remember { mutableStateOf(false) }
    var showNameBench by remember { mutableStateOf(false) }
    var showReadSlotsBench by remember { mutableStateOf(false) }
    var showDrPriorityBench by remember { mutableStateOf(false) }
    var showHapticBench by remember { mutableStateOf(false) }
    var showPtpLog by remember { mutableStateOf(false) }
    var showAppLog by remember { mutableStateOf(false) }
    var showNewPathsProbe by remember { mutableStateOf(false) }
    var showLiveSettingsBench by remember { mutableStateOf(false) }
    var showImageTransferProbe by remember { mutableStateOf(false) }
    var showCapabilityBench by remember { mutableStateOf(false) }
    var showMonoToneBench by remember { mutableStateOf(false) }
    var showScanTileGuide by remember { mutableStateOf(false) }
    var showQrScanner by remember { mutableStateOf(false) }
    // Recipes picked in Library for Compose a set; null while the sheet is closed.
    var composeSetPicks by remember { mutableStateOf<List<LibraryRecipeUiModel>?>(null) }
    var cameraSheetRevealProgress by rememberSaveable { mutableStateOf(0f) }
    SideEffect { FujiHaptics.enabled = state.settings.hapticsEnabled }

    val cameraLabel = state.camera.cameraLabels[state.camera.cameraSerial] ?: "My Camera"
    var cameraDetail by remember { mutableStateOf<Pair<Int, CameraCardUiModel>?>(null) }
    var showReadingOverlay by remember { mutableStateOf(false) }
    var editorDirty by remember { mutableStateOf(false) }
    var showDiscardEditorDialog by remember { mutableStateOf(false) }
    var pendingEditorTab by remember { mutableStateOf<AppTab?>(null) }
    val editorOpen = state.creatingRecipe || state.editorRecipe != null
    var showImportFromPhotoGuide by remember { mutableStateOf(false) }
    var showImportFromScreenshotGuide by remember { mutableStateOf(false) }
    var showSmartRefGuide by remember { mutableStateOf(false) }
    LaunchedEffect(state.editorRecipe) {
        if (showImportFromPhotoGuide && state.editorRecipe != null) {
            showImportFromPhotoGuide = false
        }
        if (showImportFromScreenshotGuide && state.editorRecipe != null) {
            showImportFromScreenshotGuide = false
        }
    }
    LaunchedEffect(state.smartRefResult, state.smartRefLoading, state.smartRefBatchActive) {
        if (showSmartRefGuide && (state.smartRefResult != null || state.smartRefLoading || state.smartRefBatchActive)) {
            showSmartRefGuide = false
        }
    }
    LaunchedEffect(state.tab) {
        showSmartRefGuide = false
        showImportFromPhotoGuide = false
        showImportFromScreenshotGuide = false
        showQrScanner = false
        showScanTileGuide = false
    }

    fun discardEditorAndContinue() {
        showDiscardEditorDialog = false
        editorDirty = false
        onCloseRecipeEditor()
        pendingEditorTab?.let(onTabChange)
        pendingEditorTab = null
    }

    fun requestEditorClose(nextTab: AppTab? = null) {
        if (!editorOpen) {
            nextTab?.let(onTabChange)
            return
        }
        if (editorDirty) {
            pendingEditorTab = nextTab
            showDiscardEditorDialog = true
        } else {
            editorDirty = false
            onCloseRecipeEditor()
            nextTab?.let(onTabChange)
        }
    }

    LaunchedEffect(state.camera.readingSlots, state.camera.isRestoringValidation, state.camera.isRearrangeValidation, state.camera.restoringSlots) {
        if (state.camera.readingSlots && !state.camera.restoringSlots && !state.camera.isRestoringValidation && !state.camera.isRearrangeValidation) {
            showReadingOverlay = true
        } else if (state.camera.restoringSlots) {
            showReadingOverlay = false
        }
    }

    LaunchedEffect(editorOpen) {
        if (!editorOpen) {
            editorDirty = false
            showDiscardEditorDialog = false
            pendingEditorTab = null
        }
    }

    overlayStackOf(
        OverlayLayer(state.detailRecipe != null) { onCloseDetail() },
        OverlayLayer(showImportFromPhotoGuide) { showImportFromPhotoGuide = false },
        OverlayLayer(showImportFromScreenshotGuide) { showImportFromScreenshotGuide = false },
        OverlayLayer(showSmartRefGuide) { showSmartRefGuide = false },
        OverlayLayer(state.smartRefLoading) { },
        OverlayLayer(state.smartRefError != null) { onSmartRefDismiss() },
        OverlayLayer(state.smartRefResult != null) { onSmartRefDismiss() },
        OverlayLayer(showQrScanner) { showQrScanner = false },
        OverlayLayer(state.shutterCheckError != null) { onShutterCheckDismiss() },
        OverlayLayer(state.shutterCheckLoading) { },
        OverlayLayer(state.shutterCount != null) { onShutterCheckDismiss() },
        OverlayLayer(state.exifImportError != null) { onExifImportErrorDismiss() },
        OverlayLayer(state.exifImportLoading) { },  // blocks back during import, no dismiss action
        OverlayLayer(state.ocrImportError != null) { onOcrImportErrorDismiss() },
        OverlayLayer(state.ocrImportLoading) { },
        OverlayLayer(state.qrImportError != null) { onQrImportErrorDismiss() },
        OverlayLayer(state.qrImportLoading) { },
        OverlayLayer(state.camera.restoringSlots) { },  // blocks back while writing the set to camera
        OverlayLayer(state.camera.rearrangingSlots) { }, // blocks back while rearranging camera slots
        OverlayLayer(showExifBench) { showExifBench = false },
        OverlayLayer(showUsbReadWriteBench) { showUsbReadWriteBench = false },
        OverlayLayer(showWriteDelayBench) { showWriteDelayBench = false },
        OverlayLayer(showNameBench) { showNameBench = false },
        OverlayLayer(showReadSlotsBench) { showReadSlotsBench = false },
        OverlayLayer(showDrPriorityBench) { showDrPriorityBench = false },
        OverlayLayer(showHapticBench) { showHapticBench = false },
        OverlayLayer(showPtpLog) { showPtpLog = false },
        OverlayLayer(showAppLog) { showAppLog = false },
        OverlayLayer(showNewPathsProbe) { showNewPathsProbe = false },
        OverlayLayer(showLiveSettingsBench) { showLiveSettingsBench = false },
        OverlayLayer(showImageTransferProbe) { showImageTransferProbe = false },
        OverlayLayer(showCapabilityBench) { showCapabilityBench = false },
        OverlayLayer(showMonoToneBench) { showMonoToneBench = false },
        OverlayLayer(showScanTileGuide) { showScanTileGuide = false },
        OverlayLayer(state.camera.showImageTuner) { onCloseCameraImageTuner() },
        OverlayLayer(showReadingOverlay) { showReadingOverlay = false },
        OverlayLayer(cameraDetail != null) { cameraDetail = null },
        OverlayLayer(editorOpen) { requestEditorClose() },
        OverlayLayer(state.library.duplicateDialog != null) { onDuplicateDismiss() },
    ).BackHandler()

    val widthClass = currentWindowWidthClass()
    // Medium and up get the side rail; only Expanded is wide enough for list beside detail.
    val showRail = widthClass.isTablet
    val libraryTwoPane = widthClass.supportsTwoPane && state.tab == AppTab.Library
    val cameraTwoPane = widthClass.supportsTwoPane && state.tab == AppTab.Camera && state.camera.connected
    val detailInPane = libraryTwoPane || cameraTwoPane

    CompositionLocalProvider(LocalWindowWidthClass provides widthClass) {
    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        val isCharging = rememberIsPhoneCharging()
        var chargingBannerDismissed by remember { mutableStateOf(false) }
        // The How to connect page covers the app header, so its close button sits at the top.
        var howToConnectOpen by remember { mutableStateOf(false) }
        LaunchedEffect(isCharging) {
            if (!isCharging) chargingBannerDismissed = false
        }

        fun handleTabChange(tab: AppTab) {
            // The open slot belongs to the Camera pane; don't carry it into Library's pane.
            if (cameraTwoPane && tab != AppTab.Camera) onCloseDetail()
            if (showImportFromPhotoGuide) {
                showImportFromPhotoGuide = false
                onTabChange(tab)
            } else if (showImportFromScreenshotGuide) {
                showImportFromScreenshotGuide = false
                onTabChange(tab)
            } else if (editorOpen && tab != state.tab) {
                requestEditorClose(tab)
            } else {
                onTabChange(tab)
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
        // Tablets get a vertical rail; a bottom bar would fling its targets to the corners.
        if (showRail) {
            AppNavRail(
                tab = state.tab,
                onTabChange = { handleTabChange(it) },
                connected = state.camera.connected,
                cameraModel = state.camera.cameraModel,
                onReconnect = onReconnect,
            )
        }
        Column(modifier = Modifier.fillMaxSize()) {
            // On tablets the rail's foot carries the camera state, so the top bar goes.
            if (state.tab == AppTab.Camera && !howToConnectOpen && !showRail) {
                AppHeader(
                    connected = state.camera.connected,
                    cameraModel = state.camera.cameraModel,
                    sheetRevealProgress = cameraSheetRevealProgress,
                    onReconnect = onReconnect,
                    showConnectionStatus = state.camera.connected,
                    showDisconnectedStatus = false,
                    showReconnectButton = state.camera.connected,
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                when (state.tab) {
                    AppTab.Camera -> {
                        if (state.camera.connected) {
                            val slotBoard: @Composable () -> Unit = { CameraConnected(
                                cameraModel = state.camera.cameraModel,
                                firmware = state.camera.firmware,
                                battery = state.camera.battery,
                                readingSlots = state.camera.readingSlots,
                                slots = state.camera.slots,
                                selectedSlotIdx = state.camera.selectedSlotIdx,
                                backingUpSlots = state.camera.backingUpSlots,
                                backingUpSlotIndex = state.camera.backingUpSlotIndex,
                                onSelectSlot = onSelectSlot,
                                onOpenDetail = {
                                    state.camera.slots.getOrNull(state.camera.selectedSlotIdx)?.let(onOpenDetail)
                                },
                                onSaveToLibrary = onSaveToLibrary,
                                writeBusy = state.writeBusy,
                                librarySaveConfirmed = state.library.saveConfirmed,
                                hasSlotBackup = state.camera.hasSlotBackup,
                                slotBackupMeta = state.camera.slotBackupMeta,
                                slotBackupSlots = state.camera.slotBackupSlots,
                                slotBackupSets = state.camera.slotBackupSets,
                                restoringSlots = state.camera.restoringSlots,
                                onBackupSlots = onBackupSlots,
                                onRestoreSlots = onRestoreSlots,
                                onDeleteSlotBackup = onDeleteSlotBackup,
                                onRenameSlotBackup = onRenameSlotBackup,
                                onSelectSlotBackup = onSelectSlotBackup,
                                onRearrangeSlots = onRearrangeCameraSlots,
                                onRearrangeValidationDismiss = onRearrangeValidationDismiss,
                                readingSlotIndex = state.camera.readingSlotIndex,
                                isRestoringValidation = state.camera.isRestoringValidation,
                                isRearrangeValidation = state.camera.isRearrangeValidation,
                                cameraSerial = state.camera.cameraSerial,
                                cameraNames = listOf(cameraLabel),
                                onOpenCameraDetail = { idx, cam -> cameraDetail = idx to cam },
                                onSheetRevealProgressChange = { cameraSheetRevealProgress = it },
                                onSaveAllToLibrary = onSaveAllToLibrary,
                                saveAllSlotsConfirmed = state.saveAllSlotsConfirmed,
                                saveAllReport = state.saveAllReport,
                                onSaveAllReportDismiss = onSaveAllReportDismiss,
                            ) }
                            if (cameraTwoPane) {
                                // Slot board on the left, the selected slot open on the right.
                                ListDetailRow(
                                    list = slotBoard,
                                    detail = { if (state.detailRecipe == null) LibraryDetailPlaceholder() },
                                )
                                LaunchedEffect(state.camera.selectedSlotIdx, state.camera.slots) {
                                    state.camera.slots.getOrNull(state.camera.selectedSlotIdx)?.let(onOpenDetail)
                                }
                            } else {
                                slotBoard()
                            }
                        } else {
                            ConnectGuide(
                            scanning = state.camera.scanning,
                            scanError = state.camera.scanError,
                            onSimulateConnect = onReconnect,
                            firstBoot = state.camera.cameraModels.isEmpty(),
                            lastCameraModel = state.camera.cameraModels.values.lastOrNull(),
                            libraryCount = state.library.recipes.size,
                            onOpenLibrary = { handleTabChange(AppTab.Library) },
                            onOpenTransfer = { handleTabChange(AppTab.Transfer) },
                            showChargingCard = isCharging && !chargingBannerDismissed &&
                                !state.update.showUpdateDialog,
                            onDismissCharging = { chargingBannerDismissed = true },
                            onScanErrorFaded = onScanErrorFaded,
                            howToConnectOpen = howToConnectOpen,
                            onHowToConnectOpenChange = { howToConnectOpen = it },
                            // Fuji webcam is a developer feature for now.
                            showWebcam = BuildConfig.MONITOR_ENABLED && BuildConfig.DEV_TOOLS_ENABLED && state.settings.developerToolsEnabled,
                        )
                        }
                    }
                    AppTab.Library -> LibraryTab(
                        settings = state.settings,
                        scrollToTopSignal = state.library.saveConfirmed,
                        twoPane = libraryTwoPane,
                        detailOpen = state.detailRecipe != null,
                        onOpenItem = onOpenLibraryItem,
                        onCloseDetail = onCloseDetail,
                        onCreateRecipe = onOpenRecipeCreator,
                        onAddGroupImage = onAddLibraryGroupImage,
                        onImportFromPhoto = { showImportFromPhotoGuide = true },
                        onImportFromScreenshot = { showImportFromScreenshotGuide = true },
                        onImportFromQr = { showQrScanner = true },
                        onScanTileGuide = { showScanTileGuide = true },
                        onComposeSet = { picks -> composeSetPicks = picks },
                    )
                    AppTab.Transfer -> TransferScreen(
                        recipes = state.library.recipes,
                        creditNoticeSeen = state.settings.creditNoticeSeen,
                        onCreditNoticeSeen = onCreditNoticeSeen,
                        onCreateRecipe = onOpenRecipeCreator,
                        onImportFromPhoto = { showImportFromPhotoGuide = true },
                        onImportFromScreenshot = { showImportFromScreenshotGuide = true },
                        onImportFromQr = { showQrScanner = true },
                        onScanTileGuide = { showScanTileGuide = true },
                    )
                    AppTab.Profile -> ProfileScreen(
                        cameraLabels = state.camera.cameraLabels,
                        cameraModels = state.camera.cameraModels,
                        cameraFirmwares = state.camera.cameraFirmwares,
                        activeCameraSerial = state.camera.cameraSerial,
                        activeCameraModel = state.camera.cameraModel,
                        activeCameraFirmware = state.camera.firmware,
                        cameraConnected = state.camera.connected,
                        onRenameCameraLabel = onRenameCameraLabel,
                        onDeleteCamera = onDeleteCamera,
                        onResetCameraLabel = onResetCameraLabel,
                        settings = state.settings,
                        onToggleLibraryShowImages = onToggleLibraryShowImages,
                        onToggleCardImageCount = onToggleCardImageCount,
                        onToggleCompactLibraryCards = onToggleCompactLibraryCards,
                        onToggleDeveloperTools = onToggleDeveloperTools,
                        onToggleReferenceImageBlur = onToggleReferenceImageBlur,
                        onToggleFavoritesOnTop = onToggleFavoritesOnTop,
                        onToggleHaptics = onToggleHaptics,
                        onSetThemeMode = onSetThemeMode,
                        onOpenCameraImageTuner = onOpenCameraImageTuner,
                        onLoadSampleLibrary = onLoadSampleLibrary,
                        onExploreDemo = onExploreDemo,
                        onOpenExifBench = { showExifBench = true },
                        onOpenUsbReadWriteBench = { showUsbReadWriteBench = true },
                        onOpenWriteDelayBench = { showWriteDelayBench = true },
                        onOpenNameBench = { showNameBench = true },
                        onOpenReadSlotsBench = { showReadSlotsBench = true },
                        onOpenDrPriorityBench = { showDrPriorityBench = true },
                        onOpenHapticBench = { showHapticBench = true },
                        onOpenPtpLog = { showPtpLog = true },
                        onOpenAppLog = { showAppLog = true },
                        onOpenNewPathsProbe = { showNewPathsProbe = true },
                        onOpenLiveSettingsBench = { showLiveSettingsBench = true },
                        onOpenImageTransferProbe = { showImageTransferProbe = true },
                        onOpenCapabilityBench = { showCapabilityBench = true },
                        onOpenMonoToneBench = { showMonoToneBench = true },
                        onAddMockCamera = onAddMockCamera,
                        onShowScanLog = onLoadCaptureLog,
                        onSetPropertyWriteDelay = onSetPropertyWriteDelay,
                        update = state.update,
                        onCheckForUpdates = onCheckForUpdates,
                        onInstallUpdate = onInstallUpdate,
                        backup = state.backup,
                        onExportBackup = onExportBackup,
                        onImportBackupMerge = onImportBackupMerge,
                        onImportBackupReplace = onImportBackupReplace,
                        onDismissBackupMessage = onDismissBackupMessage,
                        libraryRecipeCount = state.library.recipes.size,
                        libraryPhotoCount = state.library.recipes.sumOf { it.referenceImageUris.size },
                        onShutterCheck = onShutterCheck,
                        onSmartRef = { showSmartRefGuide = true },
                        onSetSmartRefSimilarityPct = onSetSmartRefSimilarityPct,
                        onSetMaxReferenceImages = onSetMaxReferenceImages,
                    )
                }

                AppOverlays(
                    detailPaneStart = if (detailInPane) detailPaneStart() else 0.dp,
                    state = state,
                    cameraLabel = cameraLabel,
                    cameraDetail = cameraDetail,
                    showExifBench = showExifBench,
                    showUsbReadWriteBench = showUsbReadWriteBench,
                    showWriteDelayBench = showWriteDelayBench,
                    showNameBench = showNameBench,
                    showReadSlotsBench = showReadSlotsBench,
                    showDrPriorityBench = showDrPriorityBench,
                    showHapticBench = showHapticBench,
                    showPtpLog = showPtpLog,
                    showAppLog = showAppLog,
                    showNewPathsProbe = showNewPathsProbe,
                    showLiveSettingsBench = showLiveSettingsBench,
                    showImageTransferProbe = showImageTransferProbe,
                    showCapabilityBench = showCapabilityBench,
                    showMonoToneBench = showMonoToneBench,
                    showImportFromPhotoGuide = showImportFromPhotoGuide,
                    showReadingOverlay = showReadingOverlay,
                    showDiscardEditorDialog = showDiscardEditorDialog,
                    onCloseDetail = onCloseDetail,
                    onWrite = onWrite,
                    onAddReferenceImage = onAddReferenceImage,
                    onRemoveReferenceImage = onRemoveReferenceImage,
                    onReorderReferenceImages = onReorderReferenceImages,
                    onToggleFavorite = onToggleFavorite,
                    onCloneLibraryRecipe = onCloneLibraryRecipe,
                    onDeleteLibraryRecipes = onDeleteLibraryRecipes,
                    onWriteLibraryRecipeToSlot = onWriteLibraryRecipeToSlot,
                    onRetryWrite = onRetryWrite,
                    onDismissWrite = onDismissWrite,
                    onOpenRecipeEditor = onOpenRecipeEditor,
                    onCloseCameraImageTuner = onCloseCameraImageTuner,
                    onImportFromPhoto = onImportFromPhoto,
                    onAddEditorReferenceImage = onAddEditorReferenceImage,
                    onRemoveEditorReferenceImage = onRemoveEditorReferenceImage,
                    onReorderEditorReferenceImages = onReorderEditorReferenceImages,
                    onSaveRecipeDraft = onSaveRecipeDraft,
                    requestEditorClose = ::requestEditorClose,
                    onEditorDirtyChange = { editorDirty = it },
                    onDiscardConfirm = ::discardEditorAndContinue,
                    onDiscardDismiss = { showDiscardEditorDialog = false; pendingEditorTab = null },
                    onReadingOverlayDismiss = { showReadingOverlay = false },
                    onCameraDetailClose = { cameraDetail = null },
                    onCameraRename = { nextName -> onRenameCameraLabel(state.camera.cameraSerial, nextName) },
                    onDuplicateSaveAsNew = onDuplicateSaveAsNew,
                    onDuplicateUpdateExisting = onDuplicateUpdateExisting,
                    onDuplicateDismiss = onDuplicateDismiss,
                    onExifBenchClose = { showExifBench = false },
                    onUsbReadWriteBenchClose = { showUsbReadWriteBench = false },
                    onWriteDelayBenchClose = { showWriteDelayBench = false },
                    onNameBenchClose = { showNameBench = false },
                    onReadSlotsBenchClose = { showReadSlotsBench = false },
                    onDrPriorityBenchClose = { showDrPriorityBench = false },
                    onHapticBenchClose = { showHapticBench = false },
                    onPtpLogClose = { showPtpLog = false },
                    onAppLogClose = { showAppLog = false },
                    onNewPathsProbeClose = { showNewPathsProbe = false },
                    onLiveSettingsBenchClose = { showLiveSettingsBench = false },
                    onImageTransferProbeClose = { showImageTransferProbe = false },
                    onCapabilityBenchClose = { showCapabilityBench = false },
                    onMonoToneBenchClose = { showMonoToneBench = false },
                    ptpLogText = rearrangeDebugLog,
                    onImportFromPhotoGuideClose = { showImportFromPhotoGuide = false },
                    showImportFromScreenshotGuide = showImportFromScreenshotGuide,
                    onImportFromScreenshotGuideClose = { showImportFromScreenshotGuide = false },
                    onImportFromScreenshot = onImportFromScreenshot,
                    showScanTileGuide = showScanTileGuide,
                    onScanTileGuideClose = { showScanTileGuide = false },
                    onExifImportErrorDismiss = onExifImportErrorDismiss,
                    onExifImportRetry = onImportFromPhoto,
                    onOcrImportErrorDismiss = onOcrImportErrorDismiss,
                    onOcrImportRetry = onImportFromScreenshot,
                    onImportQrRetry = { showQrScanner = true },
                    onQrImportErrorDismiss = onQrImportErrorDismiss,
                    showQrScanner = showQrScanner,
                    onQrScannerClose = { showQrScanner = false },
                    onQrRecipeDetected = {
                        showQrScanner = false
                        onQrRecipeDetected(it)
                    },
                    onQrScannerOpenImage = {
                        showQrScanner = false
                        onImportQrFromImage()
                    },
                    onShutterCheckDismiss = onShutterCheckDismiss,
                    onShutterCheckRetry = onShutterCheck,
                    showSmartRefGuide = showSmartRefGuide,
                    onSmartRefGuideClose = { showSmartRefGuide = false },
                    onSmartRefChoosePhoto = onSmartRefChoosePhoto,
                    onSmartRefConfirm = onSmartRefConfirm,
                    onSmartRefDismiss = onSmartRefDismiss,
                    onSmartRefConfirmAndContinue = onSmartRefConfirmAndContinue,
                    onSmartRefDismissAndContinue = onSmartRefDismissAndContinue,
                    onSmartRefCreateNew = onSmartRefCreateNew,
                    onInstallUpdate = onInstallUpdate,
                    onDismissUpdateDialog = onDismissUpdateDialog,
                    onCameraErrorClose = onScanErrorFaded,
                )
            }


            if (!showRail) {
                AppTabBar(tab = state.tab, onTabChange = { handleTabChange(it) })
            }
        }
        }

        state.captureLog?.let { log -> CaptureLogOverlay(log = log, onDismiss = onClearCaptureLog) }

        composeSetPicks?.let { picks ->
            com.ilfforever.fujisync.ui.camera.ComposeSetSheet(
                libraryRecipes = state.library.recipes,
                onDismiss = { composeSetPicks = null },
                onSave = { label, slots -> onComposeSet(label, slots) },
                preselected = picks,
                slotCount = state.camera.setSlotCount,
            )
        }
    }
    }
}
