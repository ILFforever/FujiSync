package com.ilfforever.fujisync.ui.camera

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import com.ilfforever.fujisync.ui.ChargingWarningCard
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.adaptive.ReadableWidth
import com.ilfforever.fujisync.ui.adaptive.tabletContentWidth
import com.ilfforever.fujisync.ui.camera.components.TroubleshootSheet
import com.ilfforever.fujisync.ui.camera.components.WelcomeShortcuts
import com.ilfforever.fujisync.ui.camera.components.WelcomeSwipeCards
import com.ilfforever.fujisync.ui.components.IconTool
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * The Camera tab with no camera plugged in. Before the first camera read it shows the
 * welcome cards; after that it shows the shortcuts. The scan button stays pinned below, and
 * the charging card floats over the bottom of the page while the phone charges from the camera.
 */
@Composable
fun ConnectGuide(
    scanning: Boolean = false,
    scanError: String? = null,
    onSimulateConnect: () -> Unit,
    firstBoot: Boolean = true,
    lastCameraModel: String? = null,
    libraryCount: Int = 0,
    onOpenLibrary: () -> Unit = {},
    onOpenTransfer: () -> Unit = {},
    showChargingCard: Boolean = false,
    onDismissCharging: () -> Unit = {},
) {
    var troubleshootOpen by remember { mutableStateOf(false) }
    var howToConnectOpen by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().tabletContentWidth(ReadableWidth)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                if (firstBoot) {
                    Spacer(Modifier.height(12.dp))
                    WelcomeSwipeCards()
                } else {
                    WelcomeShortcuts(
                        lastCameraDrawable = lastCameraModel?.let { cameraDrawable(it) },
                        libraryCount = libraryCount,
                        onOpenLibrary = onOpenLibrary,
                        onOpenTransfer = onOpenTransfer,
                        onOpenHowToConnect = { howToConnectOpen = true },
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(12.dp))
                PrimaryCTA(label = "Scan USB Camera", busy = scanning, enabled = !scanning, onClick = onSimulateConnect)
                if (scanError != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = scanError,
                        fontFamily = SansFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFFB05060),
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clickable { troubleshootOpen = true },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(IconTool, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(text = "Not connecting? Troubleshoot", fontFamily = SansFamily, fontSize = 13.sp, color = TextMuted)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
        ChargingCardOverlay(
            visible = showChargingCard,
            onDismiss = onDismissCharging,
            onHowToFix = { troubleshootOpen = true },
        )
        if (howToConnectOpen) {
            HowToConnectScreen(onClose = { howToConnectOpen = false })
        }
        if (troubleshootOpen) {
            TroubleshootSheet(onDismiss = { troubleshootOpen = false })
        }
    }
}

/**
 * The charging card, floating at the bottom of the page just above the tab bar.
 * A [BoxScope] receiver keeps [AnimatedVisibility] from clashing with the `ColumnScope` overload.
 */
@Composable
private fun BoxScope.ChargingCardOverlay(visible: Boolean, onDismiss: () -> Unit, onHowToFix: () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically { it / 2 } + fadeIn(),
        exit = slideOutVertically { it / 2 } + fadeOut(),
    ) {
        ChargingWarningCard(
            onDismiss = onDismiss,
            onHowToFix = onHowToFix,
            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp),
        )
    }
}
