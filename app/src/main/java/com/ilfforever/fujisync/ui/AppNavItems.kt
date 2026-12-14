package com.ilfforever.fujisync.ui

import androidx.compose.ui.graphics.vector.ImageVector
import com.ilfforever.fujisync.ui.components.IconCamera
import com.ilfforever.fujisync.ui.components.IconFolder
import com.ilfforever.fujisync.ui.components.IconProfile
import com.ilfforever.fujisync.ui.components.IconTransfer

internal data class TabItem(val id: AppTab, val label: String, val icon: ImageVector)

/**
 * The navigation destinations, shared by [AppTabBar] (phone) and [AppNavRail] (tablet) so
 * the two can never drift apart.
 */
internal fun appTabs(): List<TabItem> = listOf(
    TabItem(AppTab.Camera, "CAMERA", IconCamera),
    TabItem(AppTab.Library, "LIBRARY", IconFolder),
    TabItem(AppTab.Transfer, "TRANSFER", IconTransfer),
    TabItem(AppTab.Profile, "PROFILE", IconProfile),
)
