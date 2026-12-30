package com.ilfforever.fujisync.ui.camera

import com.ilfforever.fujisync.ui.camera.components.CustomSlotBoard
import com.ilfforever.fujisync.ui.camera.components.HomeSetButtons
import com.ilfforever.fujisync.ui.camera.components.RearrangeRecipesRow
import com.ilfforever.fujisync.ui.overlay.OverlayLayer
import com.ilfforever.fujisync.ui.overlay.BackHandler
import com.ilfforever.fujisync.ui.overlay.overlayStackOf
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.R
import com.ilfforever.fujisync.domain.model.customSlotsFor
import com.ilfforever.fujisync.ui.components.MetaRow
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.model.LibraryRecipeSource
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.SaveAllReport
import com.ilfforever.fujisync.ui.model.SlotBackupMeta
import com.ilfforever.fujisync.ui.model.SlotBackupSet
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary
import kotlinx.coroutines.launch

// The sheet rises to show its first settings where there is room under the slot board, and never
// goes below what the recipe name and summary need.
private val MIN_PEEK_HEIGHT = 178.dp
private val MAX_PEEK_HEIGHT = 236.dp
private val CAMERA_CARD_HEIGHT = 166.dp

internal data class CameraImageTuning(
    val width: Dp,
    val height: Dp,
    val offsetX: Dp,
    val offsetY: Dp,
)

data class CameraCardUiModel(
    val model: String,
    val firmware: String,
    val battery: String,
    val connected: Boolean,
    val usbId: String,
    val lastSync: String,
)

// ── Camera connected (slot board + bottom sheet) ──────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraConnected(
    cameraModel: String,
    firmware: String,
    battery: String,
    readingSlots: Boolean = false,
    slots: List<RecipeUiModel>,
    selectedSlotIdx: Int,
    backingUpSlots: Boolean = false,
    backingUpSlotIndex: Int = -1,
    onSelectSlot: (Int) -> Unit,
    onOpenDetail: () -> Unit,
    onSaveToLibrary: (LibraryRecipeSource) -> Unit,
    writeBusy: Boolean,
    librarySaveConfirmed: Boolean,
    hasSlotBackup: Boolean = false,
    slotBackupMeta: SlotBackupMeta? = null,
    slotBackupSlots: List<RecipeUiModel>? = null,
    slotBackupSets: List<SlotBackupSet> = emptyList(),
    restoringSlots: Boolean = false,
    onBackupSlots: (String) -> Unit = {},
    onRestoreSlots: () -> Unit = {},
    onDeleteSlotBackup: () -> Unit = {},
    onRenameSlotBackup: (String) -> Unit = {},
    onSelectSlotBackup: (String) -> Unit = {},
    onRearrangeSlots: (List<RecipeUiModel>) -> Unit = {},
    onRearrangeValidationDismiss: () -> Unit = {},
    readingSlotIndex: Int = -1,
    isRestoringValidation: Boolean = false,
    isRearrangeValidation: Boolean = false,
    cameraSerial: String = "",
    cameraNames: List<String> = listOf("My Camera"),
    onOpenCameraDetail: (Int, CameraCardUiModel) -> Unit = { _, _ -> },
    onSheetRevealProgressChange: (Float) -> Unit = {},
    onSaveAllToLibrary: (LibraryRecipeSource) -> Unit = {},
    saveAllSlotsConfirmed: Boolean = false,
    saveAllReport: SaveAllReport? = null,
    onSaveAllReportDismiss: () -> Unit = {},
) {
    val scaffoldState = rememberBottomSheetScaffoldState()
    val isExpanded = scaffoldState.bottomSheetState.currentValue == SheetValue.Expanded
    // All remembered state must be declared before any early returns (Compose rule)
    var showBackupSheet by remember { mutableStateOf(false) }
    var showRestoreSheet by remember { mutableStateOf(false) }
    var showSaveAllSheet by remember { mutableStateOf(false) }
    var showRearrangeSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val cameras = remember(cameraModel, firmware, battery, cameraSerial) {
        listOf(CameraCardUiModel(cameraModel, firmware, battery, connected = true, usbId = cameraSerial, lastSync = ""))
    }
    val pagerState = rememberPagerState(pageCount = { cameras.size })
    val cameraSlots = remember(cameraModel) { customSlotsFor(cameraModel) }

    LaunchedEffect(isRestoringValidation) {
        if (isRestoringValidation) showRestoreSheet = true
    }

    LaunchedEffect(isRearrangeValidation) {
        if (isRearrangeValidation) showRearrangeSheet = true
    }

    val recipe = slots.getOrNull(selectedSlotIdx) ?: if (!isRestoringValidation && !isRearrangeValidation) return else null

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        var boardHeight by remember { mutableStateOf(0.dp) }
        val peekHeight = (maxHeight - boardHeight).coerceIn(MIN_PEEK_HEIGHT, MAX_PEEK_HEIGHT)
        val sheetRevealProgress = runCatching {
            val screenHeightPx = with(density) { maxHeight.toPx() }
            val peekHeightPx = with(density) { peekHeight.toPx() }
            val partialOffsetPx = (screenHeightPx - peekHeightPx).coerceAtLeast(1f)
            ((partialOffsetPx - scaffoldState.bottomSheetState.requireOffset()) / partialOffsetPx).coerceIn(0f, 1f)
        }.getOrElse { if (isExpanded) 1f else 0f }

        LaunchedEffect(sheetRevealProgress) { onSheetRevealProgressChange(sheetRevealProgress) }

        overlayStackOf(
            OverlayLayer(isExpanded) { scope.launch { runCatching { scaffoldState.bottomSheetState.partialExpand() } } },
            OverlayLayer(showBackupSheet) { showBackupSheet = false },
            OverlayLayer(showRestoreSheet) { showRestoreSheet = false },
            OverlayLayer(showSaveAllSheet) { showSaveAllSheet = false },
            OverlayLayer(showRearrangeSheet) { showRearrangeSheet = false },
            OverlayLayer(saveAllReport != null) { onSaveAllReportDismiss() },
        ).BackHandler()

        if (recipe != null) BottomSheetScaffold(
            scaffoldState = scaffoldState,
            sheetPeekHeight = peekHeight,
            sheetContainerColor = PanelLow,
            containerColor = Bg,
            sheetTonalElevation = 0.dp,
            sheetShadowElevation = 0.dp,
            sheetDragHandle = null,
            sheetShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            sheetContent = {
                val selectedCamera = cameras[pagerState.currentPage]
                SheetContent(
                    recipe = recipe,
                    sheetRevealProgress = sheetRevealProgress,
                    peekHeight = peekHeight,
                    onOpenDetail = onOpenDetail,
                    onSaveToLibrary = {
                        onSaveToLibrary(
                            LibraryRecipeSource(
                                cameraName = cameraNames.getOrNull(pagerState.currentPage) ?: "My Camera",
                                cameraModel = selectedCamera.model,
                                usbId = selectedCamera.usbId,
                            )
                        )
                    },
                    writeBusy = writeBusy,
                    librarySaveConfirmed = librarySaveConfirmed,
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .onSizeChanged { boardHeight = with(density) { it.height.toDp() } }
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)),
                    ) { page ->
                        val cam = cameras[page]
                        CameraCard(
                            camera = cam,
                            label = cameraNames.getOrNull(page) ?: "My Camera",
                            imageTuning = cameraImageTuning(cam.model),
                            onClick = { onOpenCameraDetail(page, cam) },
                        )
                    }

                    HomeSetButtons(
                        hasSlotBackup = hasSlotBackup,
                        onBackupSlots = { showBackupSheet = true },
                        onRestoreSlots = { showRestoreSheet = true },
                    )

                    CustomSlotBoard(
                        slots = slots,
                        selectedSlotIdx = selectedSlotIdx,
                        onSelectSlot = onSelectSlot,
                        onSaveAllToLibrary = { showSaveAllSheet = true },
                    )

                    RearrangeRecipesRow(
                        enabled = !writeBusy && slots.size >= cameraSlots.size,
                        onClick = { showRearrangeSheet = true },
                    )
                }
            }
        } // end if (recipe != null)

        if (showBackupSheet) {
            BackupSheet(
                slotCount = cameraSlots.size,
                saving = backingUpSlots,
                savingSlotIndex = backingUpSlotIndex,
                onDismiss = { showBackupSheet = false },
                onConfirm = { label -> onBackupSlots(label) },
            )
        }

        if (showRestoreSheet) {
            RestoreSheet(
                cameraSlots = cameraSlots,
                meta = slotBackupMeta,
                backupSlots = slotBackupSlots,
                backupSets = slotBackupSets,
                onDismiss = { showRestoreSheet = false },
                onConfirm = { onRestoreSlots() },
                onDelete = onDeleteSlotBackup,
                onRename = onRenameSlotBackup,
                onSelectBackup = onSelectSlotBackup,
                restoreInProgress = restoringSlots,
                isRestoringValidation = isRestoringValidation,
                readingSlots = readingSlots,
                readingSlotIndex = readingSlotIndex,
                loadedSlots = slots,
            )
        }

        if (saveAllReport != null) {
            SaveAllReportSheet(report = saveAllReport, onDismiss = onSaveAllReportDismiss)
        }

        if (showSaveAllSheet) {
            val selectedCamera = cameras[pagerState.currentPage]
            SaveAllSheet(
                slots = slots,
                onDismiss = { showSaveAllSheet = false },
                onConfirm = {
                    onSaveAllToLibrary(
                        LibraryRecipeSource(
                            cameraName = cameraNames.getOrNull(pagerState.currentPage) ?: "My Camera",
                            cameraModel = selectedCamera.model,
                            usbId = selectedCamera.usbId,
                        )
                    )
                },
            )
        }

        if (showRearrangeSheet) {
            RearrangeRecipesSheet(
                slots = slots,
                slotCount = cameraSlots.size,
                writeBusy = writeBusy,
                isRearrangeValidation = isRearrangeValidation,
                readingSlots = readingSlots,
                readingSlotIndex = readingSlotIndex,
                onDismiss = {
                    showRearrangeSheet = false
                    onRearrangeValidationDismiss()
                },
                onApply = { nextSlots ->
                    onRearrangeSlots(nextSlots)
                },
            )
        }

    }
}

// ── Camera image resource per model ──────────────────────────────
internal fun cameraDrawable(model: String): Int? = when {
    model.contains("X-T30 III", ignoreCase = true) || model.contains("XT30III", ignoreCase = true) -> R.drawable.camera_xt30iii
    model.contains("X-T30 II", ignoreCase = true)  || model.contains("XT30II", ignoreCase = true)  -> R.drawable.camera_xt30ii
    model.contains("X-T30", ignoreCase = true)     || model.contains("XT30", ignoreCase = true)    -> R.drawable.camera_xt30
    model.contains("X-T50", ignoreCase = true)     || model.contains("XT50", ignoreCase = true)    -> R.drawable.camera_xt50
    model.contains("X-T5", ignoreCase = true)      || model.contains("XT5", ignoreCase = true)     -> R.drawable.camera_xt5
    model.contains("X-T4", ignoreCase = true)      || model.contains("XT4", ignoreCase = true)     -> R.drawable.camera_xt4
    model.contains("X-T3", ignoreCase = true)      || model.contains("XT3", ignoreCase = true)     -> R.drawable.camera_xt3
    model.contains("X-H2", ignoreCase = true)      || model.contains("XH2", ignoreCase = true)     -> R.drawable.camera_xh2
    model.contains("X-S20", ignoreCase = true)     || model.contains("XS20", ignoreCase = true)    -> R.drawable.camera_xs20
    model.contains("X-S10", ignoreCase = true)     || model.contains("XS10", ignoreCase = true)    -> R.drawable.camera_xs10
    model.contains("X-M5", ignoreCase = true)      || model.contains("XM5", ignoreCase = true)     -> R.drawable.camera_xm5
    model.contains("X-E5", ignoreCase = true)      || model.contains("XE5", ignoreCase = true)     -> R.drawable.camera_xe5
    model.contains("X-E4", ignoreCase = true)      || model.contains("XE4", ignoreCase = true)     -> R.drawable.camera_xe4
    model.contains("X100VI", ignoreCase = true)                                                     -> R.drawable.camera_x100vi
    model.contains("X100V", ignoreCase = true)                                                      -> R.drawable.camera_x100v
    model.contains("X-Pro3", ignoreCase = true)    || model.contains("XPro3", ignoreCase = true)   -> R.drawable.camera_xpro3
    else -> null
}

internal fun cameraImageTuning(model: String) = when {
    model.contains("X-T30 III", ignoreCase = true) || model.contains("XT30III", ignoreCase = true) ->
        CameraImageTuning(width = 460.dp, height = 430.dp, offsetX = 160.dp, offsetY = (-150).dp)
    model.contains("X-T30 II", ignoreCase = true)  || model.contains("XT30II", ignoreCase = true)  ->
        CameraImageTuning(width = 404.dp, height = 375.dp, offsetX = 110.dp, offsetY = (-71).dp)
    model.contains("X-T30", ignoreCase = true)     || model.contains("XT30", ignoreCase = true)    ->
        CameraImageTuning(width = 404.dp, height = 375.dp, offsetX = 110.dp, offsetY = (-71).dp)
    model.contains("X-T50", ignoreCase = true)     || model.contains("XT50", ignoreCase = true)    ->
        CameraImageTuning(width = 460.dp, height = 387.dp, offsetX = 145.dp, offsetY = (-120).dp)
    model.contains("X-T5", ignoreCase = true)      || model.contains("XT5", ignoreCase = true)     ->
        CameraImageTuning(width = 414.dp, height = 394.dp, offsetX = 91.dp, offsetY = (-77).dp)
    model.contains("X-T4", ignoreCase = true)      || model.contains("XT4", ignoreCase = true)     ->
        CameraImageTuning(width = 360.dp, height = 347.dp, offsetX = 61.dp, offsetY = (-46).dp)
    model.contains("X-T3", ignoreCase = true)      || model.contains("XT3", ignoreCase = true)     ->
        CameraImageTuning(width = 419.dp, height = 405.dp, offsetX = 88.dp, offsetY = (-82).dp)
    model.contains("X-H2", ignoreCase = true)      || model.contains("XH2", ignoreCase = true)     ->
        CameraImageTuning(width = 317.dp, height = 229.dp, offsetX = 47.dp, offsetY = 3.dp)
    model.contains("X-S20", ignoreCase = true)     || model.contains("XS20", ignoreCase = true)    ->
        CameraImageTuning(width = 423.dp, height = 410.dp, offsetX = 159.dp, offsetY = (-87).dp)
    model.contains("X-S10", ignoreCase = true)     || model.contains("XS10", ignoreCase = true)    ->
        CameraImageTuning(width = 334.dp, height = 317.dp, offsetX = 60.dp,  offsetY = (-37).dp)
    model.contains("X-M5", ignoreCase = true)      || model.contains("XM5", ignoreCase = true)     ->
        CameraImageTuning(width = 360.dp, height = 360.dp, offsetX = 111.dp, offsetY = (-56).dp)
    model.contains("X-E5", ignoreCase = true)      || model.contains("XE5", ignoreCase = true)     ->
        CameraImageTuning(width = 430.dp, height = 273.dp, offsetX = 157.dp, offsetY = (-1).dp)
    model.contains("X-E4", ignoreCase = true)      || model.contains("XE4", ignoreCase = true)     ->
        CameraImageTuning(width = 408.dp, height = 375.dp, offsetX = 118.dp, offsetY = (-62).dp)
    model.contains("X100VI", ignoreCase = true)                                                     ->
        CameraImageTuning(width = 420.dp, height = 325.dp, offsetX = 115.dp, offsetY = (-61).dp)
    model.contains("X100V", ignoreCase = true)                                                      ->
        CameraImageTuning(width = 337.dp, height = 343.dp, offsetX = 74.dp,  offsetY = (-62).dp)
    model.contains("X-Pro3", ignoreCase = true)    || model.contains("XPro3", ignoreCase = true)   ->
        CameraImageTuning(width = 430.dp, height = 229.dp, offsetX = 140.dp, offsetY = 14.dp)
    else ->
        CameraImageTuning(width = 317.dp, height = 229.dp, offsetX = 47.dp, offsetY = 3.dp)
}

// ── Camera card ───────────────────────────────────────────────────
@Composable
private fun CameraCard(
    camera: CameraCardUiModel,
    label: String,
    imageTuning: CameraImageTuning,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(CAMERA_CARD_HEIGHT)
            .clip(RoundedCornerShape(18.dp))
            .background(PanelLow)
            .border(1.dp, Border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        val drawableRes = cameraDrawable(camera.model)
        if (drawableRes != null) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .wrapContentSize(unbounded = true, align = Alignment.TopEnd)
                    .requiredWidth(imageTuning.width)
                    .requiredHeight(imageTuning.height)
                    .offset(x = imageTuning.offsetX, y = imageTuning.offsetY)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.horizontalGradient(0f to Color.Transparent, 0.35f to Color.Black, 1f to Color.Black),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            )
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 15.dp)) {
            SectionLabel(text = label)
            Spacer(Modifier.height(8.dp))
            Text(text = camera.model, fontFamily = SansFamily, fontWeight = FontWeight.Bold, fontSize = 44.sp, letterSpacing = (-0.5).sp, color = TextPrimary, lineHeight = 44.sp)
            Spacer(Modifier.height(15.dp))
            MetaRow("Firmware", camera.firmware)
            Spacer(Modifier.height(8.dp))
            MetaRow("Battery", camera.battery)
        }
    }
}
