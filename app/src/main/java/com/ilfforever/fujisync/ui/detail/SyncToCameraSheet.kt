package com.ilfforever.fujisync.ui.detail

import com.ilfforever.fujisync.domain.model.customSlotsFor
import com.ilfforever.fujisync.ui.theme.SheetBg
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.capability.CameraCapability
import com.ilfforever.fujisync.ui.components.CompatibilityNotice
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.detail.components.SyncSlotRow
import com.ilfforever.fujisync.ui.detail.components.WriteConfirmSheet
import com.ilfforever.fujisync.ui.detail.components.CameraVitals
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.blockingFilmSimulation
import com.ilfforever.fujisync.ui.model.compatibilitySummary
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import com.ilfforever.fujisync.ui.adaptive.SheetPlacement
import com.ilfforever.fujisync.ui.adaptive.alignment
import com.ilfforever.fujisync.ui.adaptive.enter
import com.ilfforever.fujisync.ui.adaptive.shape
import com.ilfforever.fujisync.ui.adaptive.sheetFrame
import com.ilfforever.fujisync.ui.adaptive.sheetPlacement

private val SheetColor: Color get() = SheetBg

@Composable
internal fun SyncToCameraSheet(
    connected: Boolean,
    cameraModel: String,
    cameraSlots: List<RecipeUiModel>,
    recipe: RecipeUiModel,
    writeBusy: Boolean,
    onDismiss: () -> Unit,
    onWriteToSlot: (String) -> Unit,
    /** What the attached body accepts; Unknown shows no compatibility notice. */
    capability: CameraCapability = CameraCapability.Unknown,
    cameraFirmware: String = "",
    cameraBattery: String = "",
) {
    val slotMap = cameraSlots.associateBy { it.slot }
    // Only the connected body's own slots: C1 to C4 on an X-M5, C1 to C7 where the model is unknown.
    val slotNames = remember(cameraModel) { customSlotsFor(cameraModel).map { it.label } }
    val summary = remember(recipe, capability, cameraModel) {
        compatibilitySummary(recipe, capability, cameraModel)
    }
    // The detail screen's button should stop anyone reaching this sheet with a simulation the body
    // cannot take, so this is a second latch rather than the primary gate: if some other route ever
    // opens the sheet, the write still cannot start.
    val blockedSim = remember(recipe, capability) {
        blockingFilmSimulation(recipe, capability)
    }
    var selectedSlot by remember { mutableStateOf("C1") }
    var sheetVisible by remember { mutableStateOf(false) }
    var confirmingWrite by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { sheetVisible = true }
    // Picking a slot is a short choice, so tablets show it as a centred dialog.
    val placement = sheetPlacement(tablet = SheetPlacement.Dialog)
    val sheetShape = placement.shape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onDismiss),
        contentAlignment = placement.alignment,
    ) {
        AnimatedVisibility(
            visible = sheetVisible,
            enter = placement.enter(),
        ) {
            Column(
                modifier = Modifier
                    .sheetFrame(placement)
                    .clip(sheetShape)
                    .background(SheetColor)
                    .border(1.dp, Border, sheetShape)
                    .clickable(onClick = {})
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(top = 24.dp, bottom = 12.dp),
            ) {
                SectionLabel(text = "Sync to camera", modifier = Modifier.padding(horizontal = 4.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (connected && cameraModel.isNotBlank()) cameraModel else "No camera",
                    fontFamily = SansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Text(
                    text = if (connected) "Connected over USB-C" else "Plug in your camera over USB-C to sync this recipe.",
                    fontFamily = SansFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                )
                if (connected) CameraVitals(firmware = cameraFirmware, battery = cameraBattery)

                if (!connected) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "On the camera: Connection Setting → USB Mode → USB RAW CONV.",
                        fontFamily = SansFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Spacer(Modifier.height(24.dp))
                } else {
                    Spacer(Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PanelLow)
                            .verticalScroll(rememberScrollState())
                            .padding(4.dp),
                    ) {
                        slotNames.forEach { slot ->
                            val current = slotMap[slot]
                            SyncSlotRow(
                                slot = slot,
                                recipeName = slotRecipeName(current?.name, slot),
                                sim = current?.sim,
                                selected = slot == selectedSlot,
                                onClick = { selectedSlot = slot },
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = replaceLine(slotReplacement(selectedSlot, recipe, slotMap[selectedSlot])),
                        fontFamily = SansFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    if (!summary.isEmpty) {
                        CompatibilityNotice(summary = summary)
                        Spacer(Modifier.height(14.dp))
                    }
                    PrimaryCTA(
                        label = when {
                            writeBusy -> "Writing…"
                            blockedSim != null -> "Film sim not supported"
                            else -> "Write to $selectedSlot"
                        },
                        onClick = { confirmingWrite = true },
                        busy = writeBusy,
                        enabled = !writeBusy && blockedSim == null,
                    )
                }
            }
        }
    }

    if (confirmingWrite) {
        WriteConfirmSheet(
            incoming = recipe,
            slot = selectedSlot,
            current = slotMap[selectedSlot],
            cameraModel = cameraModel,
            onConfirm = { onWriteToSlot(selectedSlot) },
            onDismiss = { confirmingWrite = false },
        )
    }
}

/** "Tidewash Neg will replace Fujicolor Superia in C4." with both names lifted. */
private fun replaceLine(replacement: SlotReplacement) = buildAnnotatedString {
    replacement.segments().forEach { segment ->
        if (segment.isName) {
            withStyle(SpanStyle(color = TextPrimary)) { append(segment.text) }
        } else {
            append(segment.text)
        }
    }
}
