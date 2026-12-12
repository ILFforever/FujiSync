package com.ilfforever.fujisync.ui.model

data class AppSettings(
    val showLibraryImages: Boolean = true,
    val showCardImageCount: Boolean = false,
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
