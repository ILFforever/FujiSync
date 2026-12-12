package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.camera.cameraDrawable
import com.ilfforever.fujisync.ui.components.IconCamera
import com.ilfforever.fujisync.ui.components.IconMoreVertical
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** One 72dp row in the Saved cameras list: a small photo, model over nickname, a more button. */
@Composable
internal fun SavedCameraRow(
    model: String,
    nickname: String,
    onOpenMenu: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable(onClick = onOpenMenu)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(width = 64.dp, height = 48.dp), contentAlignment = Alignment.Center) {
            val drawableRes = cameraDrawable(model)
            if (drawableRes != null) {
                Image(
                    painter = painterResource(drawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(width = 64.dp, height = 48.dp),
                )
            } else {
                Icon(IconCamera, contentDescription = null, tint = TextDim, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = model, fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 21.sp, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (nickname.isNotBlank() && nickname != model) {
                Text(text = nickname, fontFamily = SansFamily, fontSize = 13.sp, lineHeight = 17.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onOpenMenu),
            contentAlignment = Alignment.Center,
        ) {
            Icon(IconMoreVertical, contentDescription = "Options for $nickname", tint = TextMuted, modifier = Modifier.size(18.dp))
        }
    }
}
