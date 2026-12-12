package com.ilfforever.fujisync.ui.library.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.model.LibraryRecipeUiModel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelHigh
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** One label/value cell of the Library card's settings grid. */
internal data class LibrarySettingCell(val label: String, val value: String)

/**
 * The eight settings people compare at a glance, always in the same order so the
 * grid lines up from card to card. Returns an empty list for older recipes that
 * only carry the short summary strings, so the card can fall back to those.
 */
internal fun librarySettingCells(recipe: LibraryRecipeUiModel): List<LibrarySettingCell> =
    settingCells(recipe.effects, recipe.tone)

/** The same eight cells from raw effect and tone maps, so the camera preview can reuse them. */
internal fun settingCells(effects: Map<String, String>, tone: Map<String, String>): List<LibrarySettingCell> {
    if (effects.isEmpty() && tone.isEmpty()) return emptyList()
    fun clean(value: String?): String = value?.trim()?.takeUnless { it.isEmpty() } ?: "—"

    val drp = effects["D Range Priority"]?.trim()
    val dr = if (drp != null && drp != "Off" && drp != "—" && drp.isNotEmpty()) {
        LibrarySettingCell("DRP", drp)
    } else {
        val raw = clean(effects["Dynamic Range"])
        LibrarySettingCell("DR", raw.removePrefix("DR").trim().ifEmpty { "—" })
    }
    val grain = clean(effects["Grain Effect"])
        .replace(" Small", " S")
        .replace(" Large", " L")

    return listOf(
        dr,
        LibrarySettingCell("Grain", grain),
        LibrarySettingCell("Chrome", clean(effects["Color Chrome"])),
        LibrarySettingCell("FX Blue", clean(effects["Color Chrome FX Blue"])),
        LibrarySettingCell("Shadow", clean(tone["Shadow Tone"])),
        LibrarySettingCell("Color", clean(tone["Color"])),
        LibrarySettingCell("Highlight", clean(tone["Highlight Tone"])),
        LibrarySettingCell("Clarity", clean(tone["Clarity"])),
    )
}

/** Settings as a 4 x 2 grid on a lifted inner panel, replacing the old row of pills. */
@Composable
internal fun LibraryRecipeSettingsGrid(
    cells: List<LibrarySettingCell>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PanelHigh),
    ) {
        cells.chunked(4).forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(Border))
            }
            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                row.forEachIndexed { index, cell ->
                    if (index > 0) {
                        Box(Modifier.width(1.dp).fillMaxHeight().background(Border))
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp, end = 6.dp, top = 8.dp, bottom = 7.dp),
                    ) {
                        Text(
                            text = cell.label.uppercase(),
                            fontFamily = SansFamily,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            letterSpacing = 1.sp,
                            color = TextMuted,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = cell.value,
                            fontFamily = SansFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
