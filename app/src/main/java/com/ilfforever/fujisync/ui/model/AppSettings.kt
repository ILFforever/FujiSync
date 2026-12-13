package com.ilfforever.fujisync.ui.model

data class AppSettings(
    val showLibraryImages: Boolean = true,
    val showCardImageCount: Boolean = false,
    /** Library cards show a one-line settings summary instead of the 4 x 2 grid. */
    val compactLibraryCards: Boolean = true,
    /** Shows Developer tools in Profile. Only meaningful on builds that include dev tooling. */
    val developerToolsEnabled: Boolean = false,
    val showReferenceImageBlur: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val favoritesOnTop: Boolean = false,
    val propertyWriteDelayMs: Long = 0L,
    val smartRefSimilarityPct: Int = 65,
    val maxReferenceImages: Int = 20,
    val disclaimerAccepted: Boolean = false,
    /** Set once the "credit the maker" notice has been shown on the Transfer tab. */
    val creditNoticeSeen: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.Dark,
)
