package com.ilfforever.fujisync.ui.editor.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.decodeSampledBitmap
import com.ilfforever.fujisync.ui.components.IconClose
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import com.ilfforever.fujisync.ui.components.IconPlus
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius

@Composable
internal fun EditorReferenceImages(
    referenceImageUris: List<String>,
    maxReferenceImages: Int,
    onAddReferenceImage: () -> Unit,
    onRemoveReferenceImage: (String) -> Unit,
    onReorderReferenceImages: (Int, Int) -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val bitmaps by produceState(
        initialValue = referenceImageUris.map { it to (null as ImageBitmap?) },
        referenceImageUris,
    ) {
        value = referenceImageUris.map { it to (null as ImageBitmap?) }
        value = withContext(Dispatchers.IO) {
            referenceImageUris.map { uriString ->
                uriString to decodeSampledBitmap(context, Uri.parse(uriString))
            }
        }
    }
    val bitmapMap = remember(bitmaps) { bitmaps.toMap() }

    var localOrder by remember(referenceImageUris) { mutableStateOf(referenceImageUris) }
    var draggingUri by remember { mutableStateOf<String?>(null) }
    var dragStartIndex by remember { mutableStateOf<Int?>(null) }
    var currentDragIdx by remember { mutableStateOf<Int?>(null) }
    var dragOriginalOrder by remember { mutableStateOf(referenceImageUris) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    val imageScrollState = rememberScrollState()
    var imageRowWidthPx by remember { mutableIntStateOf(0) }
    var edgeScrollDir by remember { mutableIntStateOf(0) }
    val edgeZonePx = with(LocalDensity.current) { 64.dp.toPx() }
    LaunchedEffect(edgeScrollDir, draggingUri) {
        while (draggingUri != null && edgeScrollDir != 0) {
            val delta = edgeScrollDir * 10f
            val before = imageScrollState.value
            imageScrollState.scrollBy(delta)
            val actual = (imageScrollState.value - before).toFloat()
            if (actual != 0f) dragOffsetX += actual
            delay(16)
        }
    }

    val canAdd = referenceImageUris.size < maxReferenceImages
    Spacer(Modifier.height(16.dp))
    Column(modifier = Modifier.fillMaxWidth()) {
        Column {
            val itemWidthPx = with(LocalDensity.current) { 72.dp.toPx() }
            val itemGapPx = with(LocalDensity.current) { 8.dp.toPx() }
            val itemStridePx = itemWidthPx + itemGapPx
            Row(
                modifier = Modifier
                    .horizontalScroll(imageScrollState)
                    .onSizeChanged { imageRowWidthPx = it.width },
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                localOrder.forEachIndexed { index, uriString ->
                    val bitmap = bitmapMap[uriString] ?: return@forEachIndexed
                    val isDragging = draggingUri == uriString
                    val dragTargetIdx = if (draggingUri != null && dragStartIndex != null) {
                        (dragStartIndex!! + (dragOffsetX / itemStridePx).roundToInt())
                            .coerceIn(0, localOrder.lastIndex)
                    } else -1
                    val visualOffsetX = when {
                        isDragging -> dragOffsetX
                        draggingUri == null || dragStartIndex == null -> 0f
                        dragStartIndex!! < dragTargetIdx && index in (dragStartIndex!! + 1)..dragTargetIdx -> -itemStridePx
                        dragStartIndex!! > dragTargetIdx && index in dragTargetIdx until dragStartIndex!! -> itemStridePx
                        else -> 0f
                    }
                    key(uriString) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .graphicsLayer {
                                    translationX = visualOffsetX
                                    if (isDragging) {
                                        scaleX = 1.07f; scaleY = 1.07f; shadowElevation = 16f
                                    }
                                }
                                .zIndex(if (isDragging) 1f else 0f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (isDragging) 1.5.dp else 0.dp,
                                    color = if (isDragging) Gold.copy(alpha = 0.7f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .then(
                                    if (referenceImageUris.size > 1) {
                                        Modifier.pointerInput(uriString) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = { _ ->
                                                    FujiHaptics.perform(context, view, FujiHapticEffect.DragStart)
                                                    draggingUri = uriString
                                                    dragStartIndex = index
                                                    currentDragIdx = index
                                                    dragOriginalOrder = localOrder
                                                    dragOffsetX = 0f
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragOffsetX += dragAmount.x
                                                    val newTarget = (index + (dragOffsetX / itemStridePx).roundToInt())
                                                        .coerceIn(0, localOrder.lastIndex)
                                                    if (newTarget != currentDragIdx) {
                                                        FujiHaptics.perform(context, view, FujiHapticEffect.SoftConfirm)
                                                        currentDragIdx = newTarget
                                                    }
                                                    val itemScreenX = (dragStartIndex ?: index) * itemStridePx + dragOffsetX - imageScrollState.value
                                                    edgeScrollDir = when {
                                                        itemScreenX < edgeZonePx -> -1
                                                        itemScreenX > imageRowWidthPx - edgeZonePx -> 1
                                                        else -> 0
                                                    }
                                                },
                                                onDragEnd = {
                                                    edgeScrollDir = 0
                                                    val start = dragStartIndex
                                                    val end = currentDragIdx
                                                    if (start != null && end != null && start != end) {
                                                        FujiHaptics.perform(context, view, FujiHapticEffect.DragEnd)
                                                        val m = localOrder.toMutableList()
                                                        m.add(end, m.removeAt(start))
                                                        localOrder = m
                                                        onReorderReferenceImages(start, end)
                                                    }
                                                    draggingUri = null; dragStartIndex = null; currentDragIdx = null; dragOffsetX = 0f
                                                },
                                                onDragCancel = {
                                                    edgeScrollDir = 0
                                                    localOrder = dragOriginalOrder
                                                    draggingUri = null; dragStartIndex = null; currentDragIdx = null; dragOffsetX = 0f
                                                },
                                            )
                                        }
                                    } else Modifier
                                ),
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Bg),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(5.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.68f))
                                    .clickable { onRemoveReferenceImage(uriString) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(IconClose, contentDescription = "Remove image", tint = Color.White, modifier = Modifier.size(10.dp))
                            }
                        }
                    }
                }
                if (canAdd) {
                    AddPhotoTile(
                        showLabel = referenceImageUris.isEmpty(),
                        onClick = onAddReferenceImage,
                    )
                }
            }
            if (referenceImageUris.size > 1) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Hold and drag to rearrange",
                    fontFamily = SansFamily,
                    fontSize = 11.sp,
                    color = TextDim,
                )
            }
        }
    }
}

/** The dashed tile at the end of the photo row that adds another sample photo. */
@Composable
private fun AddPhotoTile(showLabel: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(72.dp)
            .clip(RoundedCornerShape(10.dp))
            .drawBehind {
                drawRoundRect(
                    color = TextDim,
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
                    ),
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = if (showLabel) 18.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(modifier = Modifier.size(if (showLabel) 20.dp else 72.dp), contentAlignment = Alignment.Center) {
            Icon(IconPlus, contentDescription = "Add a sample photo", tint = Gold, modifier = Modifier.size(18.dp))
        }
        if (showLabel) {
            Spacer(Modifier.width(10.dp))
            Text(text = "Add sample photos", fontFamily = SansFamily, fontSize = 14.sp, color = TextMuted)
        }
    }
}
