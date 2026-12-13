package com.ilfforever.fujisync.ui.theme

import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb

/**
 * Keeps the status bar, navigation bar and window background in step with the palette, so
 * switching to Light flips the bar icons to dark and no dark flash shows behind the app.
 */
@Composable
fun ApplySystemBars(activity: ComponentActivity) {
    val palette = ThemeState.palette
    SideEffect {
        val bars = if (palette.isLight) {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        }
        activity.enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        activity.window.setBackgroundDrawable(ColorDrawable(palette.bg.toArgb()))
    }
}
