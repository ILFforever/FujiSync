package com.ilfforever.fujisync.ui.theme

import androidx.compose.ui.graphics.Color

// Tokens read the live palette (ThemeState), so they follow the Light / Dark / AMOLED setting.
// Always read them inside a composable or a draw block; do not copy them into a top-level val.
val Bg: Color get() = ThemeState.palette.bg
val PanelLow: Color get() = ThemeState.palette.panelLow
val PanelHigh: Color get() = ThemeState.palette.panelHigh
val Border: Color get() = ThemeState.palette.border
val BorderStrong: Color get() = ThemeState.palette.borderStrong
val Gold: Color get() = ThemeState.palette.gold
val GoldDim: Color get() = Gold.copy(alpha = 0.16f)
val GoldFaint: Color get() = Gold.copy(alpha = 0.08f)
val Steel: Color get() = ThemeState.palette.steel       // secondary accent — organize / sets
val Metal: Color get() = ThemeState.palette.metal       // warm silver — camera hardware / sets
val TextPrimary: Color get() = ThemeState.palette.textPrimary
val TextMuted: Color get() = ThemeState.palette.textMuted
val TextDim: Color get() = ThemeState.palette.textDim
val GreenOnline: Color get() = ThemeState.palette.greenOnline
val SheetBg: Color get() = ThemeState.palette.sheetBg
val SheetBorder: Color get() = ThemeState.palette.sheetBorder
val ControlBg: Color get() = ThemeState.palette.controlBg
val Well: Color get() = ThemeState.palette.well
val Danger: Color get() = ThemeState.palette.danger
