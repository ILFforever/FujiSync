package com.ilfforever.fujisync.ui.library.components

import android.animation.ValueAnimator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.DeleteConfirmDialog
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.model.LibraryGroupStyle
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class OpenSetting { Name, Cover, Color }

private val DeleteRed = Color(0xFFD45B4A)

/**
 * Folder settings, opened by pressing and holding a folder. A cover header, then plain rows for
 * name, cover, emoji and color; tapping a row opens its editor under it. Delete sits at the bottom.
 */
@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun LibraryGroupEditorSheet(
    group: String,
    count: Int,
    style: LibraryGroupStyle,
    canRename: Boolean = true,
    canDelete: Boolean = true,
    onChangeStyle: (LibraryGroupStyle) -> Unit,
    onRename: (String) -> Unit,
    onAddImage: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val accent = groupAccent(style.color)
    val colorName = GroupColor.entries.firstOrNull { it.name == style.color }?.name ?: GroupColor.Gold.name
    val motionEnabled = ValueAnimator.areAnimatorsEnabled()
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(!motionEnabled) }
    var nameDraft by remember(group) { mutableStateOf(group) }
    var open by remember { mutableStateOf<OpenSetting?>(null) }
    var emojiPickerOpen by remember { mutableStateOf(false) }
    var pendingDeleteGroup by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val view = LocalView.current
    fun haptic(effect: FujiHapticEffect) = FujiHaptics.perform(context, view, effect)
    fun toggle(setting: OpenSetting) {
        haptic(FujiHapticEffect.Selection)
        open = if (open == setting) null else setting
    }

    fun dismissWithMotion() {
        haptic(FujiHapticEffect.SheetDismiss)
        if (!motionEnabled) {
            onDismiss()
            return
        }
        scope.launch {
            visible = false
            delay(180)
            onDismiss()
        }
    }

    LaunchedEffect(motionEnabled) {
        visible = true
        haptic(FujiHapticEffect.SheetOpen)
    }

    val overlayTransition = updateTransition(targetState = visible, label = "library-editor-overlay")
    val overlayAlpha by overlayTransition.animateFloat(
        transitionSpec = { tween(durationMillis = if (targetState) 170 else 120, easing = FastOutSlowInEasing) },
        label = "library-editor-overlay-alpha",
    ) { isVisible -> if (isVisible) 1f else 0f }

    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LibrarySheetOverlay.copy(alpha = 0.88f * overlayAlpha))
            .clickable(onClick = ::dismissWithMotion),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(150, easing = FastOutSlowInEasing)) + slideInVertically(
                animationSpec = tween(280, easing = FastOutSlowInEasing),
                initialOffsetY = { it / 3 },
            ),
            exit = fadeOut(tween(105, easing = FastOutSlowInEasing)) + slideOutVertically(
                animationSpec = tween(180, easing = FastOutSlowInEasing),
                targetOffsetY = { it / 4 },
            ),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .clip(sheetShape)
                    .background(LibrarySheetBg)
                    .border(1.dp, LibrarySheetBorder, sheetShape)
                    .clickable(onClick = {})
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 20.dp),
            ) {
                FolderSettingsHeader(
                    name = group,
                    count = count,
                    coverUri = style.imageUri,
                    emoji = style.icon,
                    accent = accent,
                    onDone = ::dismissWithMotion,
                )
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LibrarySheetControlBg),
                ) {
                    if (canRename) {
                        FolderSettingRow(
                            label = "Name",
                            value = group,
                            isFirst = true,
                            expanded = open == OpenSetting.Name,
                            onClick = { toggle(OpenSetting.Name) },
                        ) {
                            FolderNameField(
                                value = nameDraft,
                                canSave = nameDraft.trim().let { it.isNotBlank() && it != group },
                                onValueChange = { nameDraft = it },
                                onSave = {
                                    haptic(FujiHapticEffect.Confirm)
                                    onRename(nameDraft)
                                    open = null
                                },
                            )
                        }
                    }
                    val hasCover = style.imageUri != null
                    FolderSettingRow(
                        label = "Cover",
                        value = if (hasCover) "Photo" else "None",
                        isFirst = !canRename,
                        expanded = open == OpenSetting.Cover,
                        onClick = {
                            if (hasCover) {
                                toggle(OpenSetting.Cover)
                            } else {
                                haptic(FujiHapticEffect.Selection)
                                onAddImage()
                            }
                        },
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                            SheetTextAction("Change photo", Gold) {
                                haptic(FujiHapticEffect.Selection)
                                onAddImage()
                            }
                            SheetTextAction("Remove photo", TextMuted) {
                                haptic(FujiHapticEffect.Reject)
                                onChangeStyle(style.copy(imageUri = null))
                                open = null
                            }
                        }
                    }
                    FolderSettingRow(
                        label = "Emoji",
                        value = style.icon,
                        isFirst = false,
                        onClick = {
                            haptic(FujiHapticEffect.Selection)
                            emojiPickerOpen = true
                        },
                    )
                    FolderSettingRow(
                        label = "Color",
                        value = colorName,
                        isFirst = false,
                        expanded = open == OpenSetting.Color,
                        onClick = { toggle(OpenSetting.Color) },
                        leading = {
                            Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(accent))
                        },
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            GroupColor.entries.forEach { color ->
                                ColorSwatch(color = color.value, active = colorName == color.name) {
                                    haptic(FujiHapticEffect.Selection)
                                    onChangeStyle(style.copy(color = color.name))
                                }
                            }
                        }
                    }
                }
                if (canDelete) {
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "Delete folder",
                        fontFamily = SansFamily,
                        fontSize = 16.sp,
                        color = DeleteRed,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptic(FujiHapticEffect.Reject)
                                pendingDeleteGroup = true
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Text(
                        text = "The recipes stay in your library.",
                        fontFamily = SansFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextDim,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 2.dp),
                    )
                }
            }
        }
    }

    if (emojiPickerOpen) {
        EmojiPickerDialog(
            onPick = { emoji ->
                haptic(FujiHapticEffect.Confirm)
                if (emoji.isNotEmpty()) onChangeStyle(style.copy(icon = emoji))
                emojiPickerOpen = false
            },
            onDismiss = { emojiPickerOpen = false },
        )
    }

    if (pendingDeleteGroup) {
        DeleteConfirmDialog(
            title = group,
            body = "This folder will be deleted. The recipes inside stay in your library.",
            confirmLabel = "Delete Folder",
            onConfirm = onDelete,
            onDismiss = { pendingDeleteGroup = false },
        )
    }
}

@Composable
private fun SheetTextAction(label: String, color: Color, onClick: () -> Unit) {
    Text(
        text = label,
        fontFamily = SansFamily,
        fontSize = 15.sp,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
    )
}

@Composable
private fun ColorSwatch(color: Color, active: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .size(32.dp)
            .border(2.dp, if (active) TextPrimary else Color.Transparent, shape)
            .padding(4.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(color)
            .clickable(onClick = onClick),
    )
}
