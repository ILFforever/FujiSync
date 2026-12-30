package com.ilfforever.fujisync.ui.smartref.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.smartref.SmartRefPhoto
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold

private val ThumbShape = RoundedCornerShape(10.dp)

/** Photos side by side. With [onToggle] each one can be tapped in or out; without it they only show. */
@Composable
internal fun SmartRefPhotoStrip(photos: List<SmartRefPhoto>, onToggle: ((SmartRefPhoto) -> Unit)?) {
    LazyRow(
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(photos) { photo -> PhotoThumb(photo, onToggle) }
    }
}

@Composable
private fun PhotoThumb(photo: SmartRefPhoto, onToggle: ((SmartRefPhoto) -> Unit)?) {
    val picked = onToggle != null && photo.included
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(ThumbShape)
            .background(Border)
            .then(if (picked) Modifier.border(1.5.dp, Gold, ThumbShape) else Modifier)
            .then(
                if (onToggle != null) {
                    Modifier.toggleable(value = photo.included, role = Role.Checkbox) { onToggle(photo) }
                } else {
                    Modifier
                },
            ),
    ) {
        AsyncImage(
            model = photo.uri,
            contentDescription = "Photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().padding(if (picked) 1.5.dp else 0.dp).clip(ThumbShape).alpha(if (picked) 1f else 0.4f),
        )
        if (picked) {
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp).size(18.dp).clip(CircleShape).background(Gold),
                contentAlignment = Alignment.Center,
            ) {
                Icon(IconCheck, contentDescription = null, tint = Bg, modifier = Modifier.size(12.dp))
            }
        }
    }
}
