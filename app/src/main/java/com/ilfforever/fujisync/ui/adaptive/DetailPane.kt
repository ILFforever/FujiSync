package com.ilfforever.fujisync.ui.adaptive

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * True for pages drawn in the right-hand pane of a tablet list-detail layout. Such pages
 * drop their back arrow: the list beside them is the way to another page.
 */
val LocalInDetailPane = staticCompositionLocalOf { false }
