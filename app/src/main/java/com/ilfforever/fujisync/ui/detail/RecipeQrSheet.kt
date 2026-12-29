package com.ilfforever.fujisync.ui.detail

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.data.qr.RecipeQr
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Shows a recipe as a QR code another phone can scan, with a button to share it as a card. */
@Composable
internal fun RecipeQrSheet(
    recipe: RecipeUiModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = recipe) {
        value = withContext(Dispatchers.Default) {
            RecipeQr.createBitmap(RecipeQr.encode(recipe))
        }
    }
    val line = listOfNotNull(
        recipe.sim.takeIf { it.isNotBlank() },
        recipe.saved?.let { "Saved $it" },
    ).joinToString(" · ").ifEmpty { null }

    PopupSheet(label = "Share recipe", title = recipe.name, line = line, onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PanelLow)
                .padding(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                val readyBitmap = bitmap
                if (readyBitmap != null) {
                    Image(
                        bitmap = readyBitmap.asImageBitmap(),
                        contentDescription = "Recipe QR code",
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    QrLoading()
                }
            }
            Text(
                text = "Scan it in FujiSync to add this recipe to a library.",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextMuted,
                modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 10.dp, bottom = 2.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        PrimaryCTA(
            label = "Share recipe card",
            enabled = bitmap != null,
            onClick = {
                bitmap?.let { qr ->
                    scope.launch(Dispatchers.IO) { shareRecipeQr(context, recipe, qr) }
                }
            },
        )
    }
}

@Composable
private fun QrLoading() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), color = Gold, strokeWidth = 2.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Making the code",
            fontFamily = SansFamily,
            fontSize = 12.sp,
            color = Bg.copy(alpha = 0.68f),
        )
    }
}
