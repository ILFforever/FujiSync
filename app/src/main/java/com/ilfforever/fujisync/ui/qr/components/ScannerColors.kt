package com.ilfforever.fujisync.ui.qr.components

import androidx.compose.ui.graphics.Color
import com.ilfforever.fujisync.ui.theme.DarkPalette

// The live camera picture sits behind these, so they stay light-on-dark in every app theme.
internal val OnCamera: Color = DarkPalette.textPrimary
internal val OnCameraMuted: Color = DarkPalette.textPrimary.copy(alpha = 0.72f)
internal val CameraGold: Color = DarkPalette.gold
internal val CameraGlass: Color = Color.Black.copy(alpha = 0.5f)
internal val CameraGlassEdge: Color = Color.White.copy(alpha = 0.12f)
