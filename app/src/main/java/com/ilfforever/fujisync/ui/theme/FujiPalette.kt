package com.ilfforever.fujisync.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** Every themed colour in the app. One instance per look; see [DarkPalette], [AmoledPalette], [LightPalette]. */
data class FujiPalette(
    val isLight: Boolean,
    val bg: Color,
    val panelLow: Color,
    val panelHigh: Color,
    val border: Color,
    val borderStrong: Color,
    val gold: Color,
    val steel: Color,
    val metal: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val textDim: Color,
    val greenOnline: Color,
    val sheetBg: Color,
    val sheetBorder: Color,
    /** Fields, pills and controls that sit on a sheet. */
    val controlBg: Color,
    /** Cool-grey wells behind photos and folder art. */
    val well: Color,
    val danger: Color,
)

val DarkPalette = FujiPalette(
    isLight = false,
    bg = Color(0xFF0D0D0D),
    panelLow = Color(0xFF161413),
    panelHigh = Color(0xFF1F1B18),
    border = Color(0x0FFFFFFF),
    borderStrong = Color(0x1AFFFFFF),
    gold = Color(0xFFC99A4E),
    steel = Color(0xFF6B8CAE),
    metal = Color(0xFFA8A29C),
    textPrimary = Color(0xFFF5F1EC),
    textMuted = Color(0xFF8A847E),
    textDim = Color(0xFF5B5650),
    greenOnline = Color(0xFF52C76A),
    sheetBg = Color(0xFF0F0E0C),
    sheetBorder = Color(0xFF201D18),
    controlBg = Color(0xFF141210),
    well = Color(0xFF171512),
    danger = Color(0xFFD94040),
)

/** True black for OLED panels; cards stay lifted by tone so they do not sink into the background. */
val AmoledPalette = DarkPalette.copy(
    bg = Color(0xFF000000),
    panelLow = Color(0xFF111010),
    panelHigh = Color(0xFF1B1917),
    sheetBg = Color(0xFF050505),
    sheetBorder = Color(0xFF1C1A17),
    controlBg = Color(0xFF0E0D0C),
    well = Color(0xFF121110),
)

val LightPalette = FujiPalette(
    isLight = true,
    bg = Color(0xFFF4F0EA),
    panelLow = Color(0xFFFCFAF7),
    panelHigh = Color(0xFFECE6DD),
    border = Color(0x14000000),
    borderStrong = Color(0x24000000),
    gold = Color(0xFF9C7127),
    steel = Color(0xFF4F6F92),
    metal = Color(0xFF7A746D),
    textPrimary = Color(0xFF1B1814),
    textMuted = Color(0xFF6A645D),
    textDim = Color(0xFF9B958D),
    greenOnline = Color(0xFF2E9A49),
    sheetBg = Color(0xFFFAF7F2),
    sheetBorder = Color(0xFFE2DBD0),
    controlBg = Color(0xFFEFE9E0),
    well = Color(0xFFE6DFD4),
    danger = Color(0xFFC23B3B),
)

/**
 * The palette every colour token reads from. It is snapshot state, so a composable that reads
 * a token (see Color.kt) recomposes when the palette changes.
 */
object ThemeState {
    var palette by mutableStateOf(DarkPalette)
}
