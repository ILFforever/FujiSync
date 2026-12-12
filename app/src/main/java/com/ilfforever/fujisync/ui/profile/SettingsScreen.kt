package com.ilfforever.fujisync.ui.profile

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.BuildConfig
import com.ilfforever.fujisync.ui.model.AppSettings
import com.ilfforever.fujisync.ui.model.ThemeMode
import com.ilfforever.fujisync.ui.profile.components.ProfileGroupLabel
import com.ilfforever.fujisync.ui.profile.components.ProfileInsetDivider
import com.ilfforever.fujisync.ui.profile.components.ProfilePanel
import com.ilfforever.fujisync.ui.profile.components.ProfileSubPage
import com.ilfforever.fujisync.ui.profile.components.SettingSegmentedRow
import com.ilfforever.fujisync.ui.profile.components.SettingStepperRow
import com.ilfforever.fujisync.ui.profile.components.SettingToggleRow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

private const val PhotosStep = 5
private const val PhotosMin = 5
private const val PhotosMax = 100

/**
 * Smart reference's match level is stored as a percentage (40–90). The page offers three
 * words instead; each maps to one percentage, and any stored value reads as the nearest word.
 */
private val MatchLevels = listOf("Loose" to 50, "Normal" to 65, "Strict" to 80)

private fun matchLevelIndex(pct: Int): Int = when {
    pct < 58 -> 0
    pct < 73 -> 1
    else -> 2
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onToggleLibraryShowImages: () -> Unit,
    onToggleCardImageCount: () -> Unit = {},
    onToggleReferenceImageBlur: () -> Unit = {},
    onToggleFavoritesOnTop: () -> Unit = {},
    onToggleHaptics: () -> Unit = {},
    onSetThemeMode: (ThemeMode) -> Unit = {},
    onToggleCompactLibraryCards: () -> Unit = {},
    onToggleDeveloperTools: () -> Unit = {},
    onSetSmartRefSimilarityPct: (Int) -> Unit = {},
    onSetMaxReferenceImages: (Int) -> Unit = {},
    onBack: () -> Unit,
) {
    ProfileSubPage(title = "Settings", onBack = onBack) {
        ProfileGroupLabel("Appearance")
        ProfilePanel {
            SettingSegmentedRow(
                title = "Theme",
                options = ThemeMode.entries.map { it.label },
                selectedIndex = settings.themeMode.ordinal,
                onSelect = { index -> onSetThemeMode(ThemeMode.entries[index]) },
            )
        }
        Text(
            text = if (settings.themeMode == ThemeMode.Auto) "Light by day, dark at night, following your phone." else themeNote(settings.themeMode),
            fontFamily = SansFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp),
        )

        ProfileGroupLabel("Library")
        ProfilePanel {
            SettingToggleRow("Compact cards", settings.compactLibraryCards, onToggleCompactLibraryCards)
            ProfileInsetDivider()
            SettingToggleRow("Photos on cards", settings.showLibraryImages, onToggleLibraryShowImages)
            ProfileInsetDivider()
            SettingToggleRow("Photo count on cards", settings.showCardImageCount, onToggleCardImageCount)
            ProfileInsetDivider()
            SettingToggleRow("Favorites first", settings.favoritesOnTop, onToggleFavoritesOnTop)
            ProfileInsetDivider()
            SettingStepperRow(
                title = "Photos per recipe",
                value = settings.maxReferenceImages.toString(),
                canDecrease = settings.maxReferenceImages > PhotosMin,
                canIncrease = settings.maxReferenceImages < PhotosMax,
                onDecrease = { onSetMaxReferenceImages((settings.maxReferenceImages - PhotosStep).coerceAtLeast(PhotosMin)) },
                onIncrease = { onSetMaxReferenceImages((settings.maxReferenceImages + PhotosStep).coerceAtMost(PhotosMax)) },
            )
            ProfileInsetDivider()
            SettingToggleRow("Soft preview while photos load", settings.showReferenceImageBlur, onToggleReferenceImageBlur)
        }

        ProfileGroupLabel("Smart reference")
        ProfilePanel {
            SettingSegmentedRow(
                title = "Match",
                options = MatchLevels.map { it.first },
                selectedIndex = matchLevelIndex(settings.smartRefSimilarityPct),
                onSelect = { index -> onSetSmartRefSimilarityPct(MatchLevels[index].second) },
            )
        }
        Text(
            text = "Go stricter if a big library keeps suggesting recipes that don't fit the photo.",
            fontFamily = SansFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp),
        )

        ProfileGroupLabel("Phone")
        ProfilePanel {
            SettingToggleRow("Vibrate on taps", settings.hapticsEnabled, onToggleHaptics)
        }

        if (BuildConfig.DEV_TOOLS_ENABLED) {
            ProfileGroupLabel("Developer")
            ProfilePanel {
                SettingToggleRow("Developer tools", settings.developerToolsEnabled, onToggleDeveloperTools)
            }
        }
    }
}

private fun themeNote(mode: ThemeMode): String = when (mode) {
    ThemeMode.Light -> "Warm paper tones."
    ThemeMode.Dark -> "Warm near-black."
    ThemeMode.Amoled -> "True black, easier on the battery of OLED screens."
    ThemeMode.Auto -> ""
}
