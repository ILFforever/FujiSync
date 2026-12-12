package com.ilfforever.fujisync.ui.detail.components

import android.net.Uri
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ilfforever.fujisync.ui.components.FilmSimBadgeImage
import com.ilfforever.fujisync.ui.components.IconPlus
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val HeroShape = RoundedCornerShape(16.dp)

/**
 * The recipe's card at the top of the page: sample photos flush across the top,
 * then the film sim line, the name and the note.
 */
@Composable
internal fun RecipeDetailHero(
    recipe: RecipeUiModel,
    interactionsEnabled: Boolean,
    onExpandImage: (Int) -> Unit,
    onAddPhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(PanelLow)
            .border(1.dp, Border, HeroShape),
    ) {
        if (recipe.referenceImageUris.isNotEmpty()) {
            DetailPhotoPager(
                uris = recipe.referenceImageUris,
                enabled = interactionsEnabled,
                onExpandImage = onExpandImage,
            )
        }
        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilmSimBadgeImage(sim = recipe.sim, size = 20.dp)
                Text(
                    text = recipe.sim.uppercase(),
                    fontFamily = SansFamily,
                    fontSize = 12.sp,
                    letterSpacing = 2.4.sp,
                    color = TextMuted,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                val where = when {
                    recipe.slot.isNotEmpty() -> "In ${recipe.slot}"
                    recipe.saved != null -> "Saved ${recipe.saved}"
                    else -> null
                }
                if (where != null) {
                    Text(text = where, fontFamily = SansFamily, fontSize = 12.sp, color = TextDim, maxLines = 1)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = recipe.name,
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 34.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.4).sp,
                color = TextPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = recipe.description.ifEmpty { "No note yet." },
                fontFamily = SansFamily,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = if (recipe.description.isNotEmpty()) TextMuted else TextDim,
            )
            if (recipe.referenceImageUris.isEmpty()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = interactionsEnabled, onClick = onAddPhoto)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(IconPlus, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Text(text = "Add a sample photo", fontFamily = SansFamily, fontSize = 14.sp, color = Gold)
                }
            }
        }
    }
}

@Composable
private fun DetailPhotoPager(uris: List<String>, enabled: Boolean, onExpandImage: (Int) -> Unit) {
    val context = LocalContext.current
    val pagerState = rememberPagerState { uris.size }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clipToBounds(),
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = uris.size > 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(Uri.parse(uris[page]))
                    .crossfade(true)
                    .build(),
                contentDescription = "Sample photo ${page + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .background(PanelHigh)
                    .clickable(enabled = enabled) { onExpandImage(page) },
            )
        }
        if (uris.size > 1) {
            Text(
                text = "${pagerState.currentPage + 1} / ${uris.size}",
                fontFamily = SansFamily,
                fontSize = 11.sp,
                color = TextPrimary.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Bg.copy(alpha = 0.6f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            )
        }
    }
}
