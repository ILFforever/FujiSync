package com.ilfforever.fujisync.ui.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.components.recipePropertyRows
import com.ilfforever.fujisync.ui.model.RecipeUiModel
import com.ilfforever.fujisync.ui.model.formatExposureComp
import com.ilfforever.fujisync.ui.model.sourceCameraDisplayName
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val PanelShape = RoundedCornerShape(14.dp)

/** Every settings section of a recipe, in page order. Empty sections are left out. */
@Composable
internal fun RecipeDetailSections(recipe: RecipeUiModel, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        DetailSection("Effects", recipePropertyRows(recipe.effects))
        DetailSection("Tone", recipePropertyRows(recipe.tone))
        DetailSection("White balance", recipePropertyRows(recipe.wb))
        DetailSection("Shooting", shootingRows(recipe), aside = "Optional")
        DetailSection("Saved from", savedFromRows(recipe))
        CreditSection(recipe)
    }
}

@Composable
private fun DetailSection(label: String, rows: List<Pair<String, String>>, aside: String? = null) {
    if (rows.isEmpty()) return
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 24.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionLabel(text = label, modifier = Modifier.weight(1f))
        if (aside != null) {
            Text(text = aside, fontFamily = SansFamily, fontSize = 12.sp, color = TextDim)
        }
    }
    DetailPanel {
        rows.forEachIndexed { i, (k, v) ->
            DetailRow(label = k, value = v)
            if (i < rows.lastIndex) DetailDivider()
        }
    }
}

@Composable
private fun DetailPanel(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PanelShape)
            .background(PanelLow)
            .border(1.dp, Border, PanelShape),
    ) { content() }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, fontFamily = SansFamily, fontSize = 14.sp, color = TextMuted)
        Spacer(Modifier.weight(1f).padding(start = 16.dp))
        Text(
            text = value,
            fontFamily = SansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = TextPrimary,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun DetailDivider() {
    Box(
        modifier = Modifier
            .padding(start = 16.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(Border),
    )
}

private fun shootingRows(recipe: RecipeUiModel): List<Pair<String, String>> = buildList {
    val isoMin = recipe.isoMin
    val isoMax = recipe.isoMax
    rangeText(isoMin?.toString(), isoMax?.toString(), isoMin == isoMax)?.let { add("ISO" to it) }
    val evMin = recipe.exposureCompMin
    val evMax = recipe.exposureCompMax
    rangeText(evMin?.let { formatExposureComp(it) }, evMax?.let { formatExposureComp(it) }, evMin == evMax)
        ?.let { add("Exposure comp" to it) }
    if (recipe.sensorGens.isNotEmpty()) {
        add("Sensors" to recipe.sensorGens.joinToString(" or ") { "X-Trans $it" })
    }
}

private fun rangeText(min: String?, max: String?, same: Boolean): String? = when {
    min != null && max != null && same -> min
    min != null && max != null -> "$min to $max"
    min != null -> "$min or more"
    max != null -> "Up to $max"
    else -> null
}

private fun savedFromRows(recipe: RecipeUiModel): List<Pair<String, String>> {
    val camera = recipe.sourceCameraDisplayName() ?: return emptyList()
    return buildList {
        add("Camera" to camera)
        recipe.saved?.let { add("Added" to it) }
        recipe.sourceUsbId?.let { add("USB ID" to it) }
    }
}

@Composable
private fun CreditSection(recipe: RecipeUiModel) {
    val url = recipe.sourceUrl ?: return
    val label = recipe.sourceLabel ?: "Source"
    val creator = if (recipe.sourceLabel == "Fuji X Weekly") "Ritchie Roesch" else null
    val uriHandler = LocalUriHandler.current
    SectionLabel(text = "Credit", modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 10.dp))
    DetailPanel {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { uriHandler.openUri(url) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, fontFamily = SansFamily, fontSize = 14.sp, color = TextPrimary)
                if (creator != null) {
                    Text(text = "By $creator", fontFamily = SansFamily, fontSize = 12.sp, color = TextDim)
                }
            }
            Text(text = "Open original", fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Gold)
        }
    }
}
