package com.ilfforever.fujisync.ui.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconQrCode
import com.ilfforever.fujisync.ui.components.IconScan
import com.ilfforever.fujisync.ui.components.IconShare
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.components.Wordmark
import com.ilfforever.fujisync.ui.adaptive.LocalWindowWidthClass
import com.ilfforever.fujisync.ui.adaptive.ReadableWidth
import com.ilfforever.fujisync.ui.adaptive.WideContentWidth
import com.ilfforever.fujisync.ui.adaptive.tabletContentWidth
import com.ilfforever.fujisync.ui.detail.RecipeQrSheet
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary
import com.ilfforever.fujisync.ui.transfer.components.TransferCreateCard
import com.ilfforever.fujisync.ui.transfer.components.TransferCreditModal
import com.ilfforever.fujisync.ui.transfer.components.TransferJpegCard
import com.ilfforever.fujisync.ui.transfer.components.TransferListPanel
import com.ilfforever.fujisync.ui.transfer.components.TransferListRow
import com.ilfforever.fujisync.ui.transfer.components.TransferScanCard
import com.ilfforever.fujisync.ui.transfer.components.TransferSharePicker

/**
 * Recipe movement hub — every way a recipe gets into the library, and every way one leaves.
 * Replaces the Discover tab in lean builds; the Library "add" drawer still offers the same
 * import actions for people who start from the library.
 */
@Composable
fun TransferScreen(
    recipes: List<LibraryRecipeUiModel>,
    creditNoticeSeen: Boolean,
    onCreditNoticeSeen: () -> Unit,
    onCreateRecipe: () -> Unit,
    onImportFromPhoto: () -> Unit,
    onImportFromScreenshot: () -> Unit,
    onImportFromQr: () -> Unit,
    onScanTileGuide: () -> Unit,
) {
    var showSharePicker by remember { mutableStateOf(false) }
    var qrRecipe by remember { mutableStateOf<RecipeUiModel?>(null) }
    val hasRecipes = recipes.isNotEmpty()
    val widthClass = LocalWindowWidthClass.current
    val twoColumn = widthClass.supportsTwoPane

    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .tabletContentWidth(if (twoColumn) WideContentWidth else ReadableWidth),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Bg)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.height(28.dp), contentAlignment = Alignment.CenterStart) {
                    Wordmark()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
            ) {
                Text(
                    text = "Transfer",
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-0.8).sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )

                // The two sections are independent, so a wide screen shows them abreast.
                if (twoColumn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        Box(Modifier.weight(1f)) {
                            BringInSection(
                                onCreateRecipe = onCreateRecipe,
                                onImportFromScreenshot = onImportFromScreenshot,
                                onImportFromQr = onImportFromQr,
                                onImportFromPhoto = onImportFromPhoto,
                                onScanTileGuide = onScanTileGuide,
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            SendOutSection(hasRecipes = hasRecipes, onShare = { showSharePicker = true })
                        }
                    }
                } else {
                    BringInSection(
                        onCreateRecipe = onCreateRecipe,
                        onImportFromScreenshot = onImportFromScreenshot,
                        onImportFromQr = onImportFromQr,
                        onImportFromPhoto = onImportFromPhoto,
                        onScanTileGuide = onScanTileGuide,
                    )
                    SendOutSection(hasRecipes = hasRecipes, onShare = { showSharePicker = true })
                }

                Spacer(Modifier.height(32.dp))
            }
        }

        if (showSharePicker) {
            TransferSharePicker(
                recipes = recipes,
                onPick = { picked ->
                    showSharePicker = false
                    qrRecipe = picked.toShareRecipe()
                },
                onDismiss = { showSharePicker = false },
            )
        }

        qrRecipe?.let { recipe ->
            RecipeQrSheet(
                recipe = recipe,
                onDismiss = { qrRecipe = null },
            )
        }

        if (!creditNoticeSeen) {
            TransferCreditModal(onDismiss = onCreditNoticeSeen)
        }
    }
}

/** Ways in, weighted by use: Create first, then Scan, then From a JPEG, then the rest. */
@Composable
private fun BringInSection(
    onCreateRecipe: () -> Unit,
    onImportFromScreenshot: () -> Unit,
    onImportFromQr: () -> Unit,
    onImportFromPhoto: () -> Unit,
    onScanTileGuide: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionLabel(text = "Bring in", modifier = Modifier.padding(start = 4.dp, top = 14.dp, bottom = 12.dp))
        TransferCreateCard(onClick = onCreateRecipe)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TransferScanCard(onClick = onImportFromScreenshot, modifier = Modifier.weight(1.55f))
            TransferJpegCard(onClick = onImportFromPhoto, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        TransferListPanel {
            TransferListRow(icon = IconQrCode, title = "Scan a QR code", hint = "From another FujiSync user", onClick = onImportFromQr)
            TransferListRow(
                icon = IconScan,
                title = "Scan from anywhere",
                hint = "Scan any recipe from quick settings",
                onClick = onScanTileGuide,
                showDivider = true,
            )
        }
    }
}

/** Ways out. Composing a camera set lives in Library now (long press a recipe). */
@Composable
private fun SendOutSection(
    hasRecipes: Boolean,
    onShare: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionLabel(text = "Send out", modifier = Modifier.padding(start = 4.dp, top = 22.dp, bottom = 10.dp))
        TransferListPanel {
            TransferListRow(
                icon = IconShare,
                title = "Share a recipe",
                hint = if (hasRecipes) "QR code or share card" else "Add a recipe to your library first",
                enabled = hasRecipes,
                onClick = onShare,
            )
        }
    }
}

/** [RecipeQr] ignores the slot label, so library recipes share with an empty slot. */
private fun LibraryRecipeUiModel.toShareRecipe() = RecipeUiModel(
    libraryId = id,
    slot = "",
    name = name,
    sim = sim,
    pills = pills,
    description = description,
    effects = effects,
    tone = tone,
    wb = wb,
    saved = saved,
    sourceCameraName = sourceCameraName,
    sourceCameraModel = sourceCameraModel,
    sourceUsbId = sourceUsbId,
    sourceUrl = sourceUrl,
    sourceLabel = sourceLabel,
    referenceImageUris = referenceImageUris,
    groupIds = groupIds,
    favorite = favorite,
    isoMin = isoMin,
    isoMax = isoMax,
    exposureCompMin = exposureCompMin,
    exposureCompMax = exposureCompMax,
    sensorGens = sensorGens,
)
