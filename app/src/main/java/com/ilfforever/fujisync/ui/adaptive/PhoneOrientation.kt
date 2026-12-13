package com.ilfforever.fujisync.ui.adaptive

import android.app.Activity
import android.content.pm.ActivityInfo

/** Below this smallest width the device is a phone (or a folded foldable's cover screen). */
private const val PhoneSmallestWidthDp = 600

/**
 * Keeps phones upright and lets everything larger rotate freely.
 *
 * Phones get portrait, because every phone layout is built for it. Tablets and unfolded
 * foldables are left unspecified: Android 16 ignores orientation locks there anyway, and
 * Google Play's large-screen guidelines expect those screens to rotate. Deciding at runtime
 * (not in the manifest) is what lets one APK do both; folding or unfolding recreates the
 * activity, so this runs again with the new screen.
 */
fun Activity.lockPortraitOnPhones() {
    val isPhone = resources.configuration.smallestScreenWidthDp < PhoneSmallestWidthDp
    val wanted = if (isPhone) {
        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    } else {
        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    if (requestedOrientation != wanted) requestedOrientation = wanted
}
