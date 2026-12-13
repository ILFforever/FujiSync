@file:Suppress("DEPRECATION", "DEPRECATION_ERROR")

package com.ilfforever.fujisync.ui.theme

import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationInstance
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.ilfforever.fujisync.ui.model.ThemeMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.drawscope.ContentDrawScope

private fun schemeFor(p: FujiPalette) = (if (p.isLight) lightColorScheme() else darkColorScheme()).copy(
    background = p.bg,
    onBackground = p.textPrimary,
    surface = p.panelLow,
    onSurface = p.textPrimary,
    surfaceVariant = p.panelHigh,
    onSurfaceVariant = p.textMuted,
    primary = p.gold,
    onPrimary = p.bg,
    outline = p.border,
    outlineVariant = p.borderStrong,
    error = p.danger,
)

/** Resolves the saved [ThemeMode] to a palette; Auto follows the phone's day/night setting. */
@Composable
fun paletteFor(mode: ThemeMode): FujiPalette {
    val systemDark = isSystemInDarkTheme()
    return when (mode) {
        ThemeMode.Light -> LightPalette
        ThemeMode.Dark -> DarkPalette
        ThemeMode.Amoled -> AmoledPalette
        ThemeMode.Auto -> if (systemDark) DarkPalette else LightPalette
    }
}

private object NoClickIndication : Indication {
    @Composable
    override fun rememberUpdatedInstance(interactionSource: InteractionSource): IndicationInstance =
        NoClickIndicationInstance
}

private object NoClickIndicationInstance : IndicationInstance {
    override fun ContentDrawScope.drawIndication() {
        drawContent()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FujiRecipesTheme(mode: ThemeMode = ThemeMode.Dark, content: @Composable () -> Unit) {
    val palette = paletteFor(mode)
    // Written before the children compose, so every token they read already has the new look.
    if (ThemeState.palette != palette) ThemeState.palette = palette
    MaterialTheme(
        colorScheme = schemeFor(palette),
        typography = FujiTypography,
    ) {
        CompositionLocalProvider(
            LocalIndication provides NoClickIndication,
            LocalRippleConfiguration provides null,
            content = content,
        )
    }
}
