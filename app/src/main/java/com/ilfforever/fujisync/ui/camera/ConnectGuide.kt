package com.ilfforever.fujisync.ui.camera

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.adaptive.LocalWindowWidthClass
import com.ilfforever.fujisync.ui.adaptive.ReadableWidth
import com.ilfforever.fujisync.ui.camera.components.WelcomeConnectPanel
import com.ilfforever.fujisync.ui.adaptive.tabletContentWidth
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.camera.components.NoCameraHint
import com.ilfforever.fujisync.ui.camera.components.ScanErrorNotice
import com.ilfforever.fujisync.ui.camera.components.floatAbove
import com.ilfforever.fujisync.ui.camera.components.TroubleshootSheet
import com.ilfforever.fujisync.ui.camera.components.WelcomeShortcuts
import com.ilfforever.fujisync.ui.camera.components.WelcomeSwipeCards
import com.ilfforever.fujisync.ui.components.IconTool
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * The Camera tab with no camera plugged in. Before the first camera read it shows the
 * welcome cards; after that it shows the shortcuts. The scan button stays pinned below, and what
 * a scan has to say floats just above it.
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
    /** The last scan saw no Fujifilm camera at all, as opposed to one in the wrong USB mode. */
    noCameraFound: Boolean = false,
    onScanErrorFaded: () -> Unit = {},
    howToConnectOpen: Boolean = false,
    onHowToConnectOpenChange: (Boolean) -> Unit = {},
    showWebcam: Boolean = false,
) {
    var troubleshootOpen by remember { mutableStateOf(false) }
    val power = rememberPhonePower()
    val hint = power.takeIf { noCameraFound && it != PhonePower.None }
    // Pulling the cable out answers the hint, so the scan result goes with it.
    var hintShown by remember { mutableStateOf(false) }
    LaunchedEffect(hint) {
        if (hint == null && hintShown && noCameraFound) onScanErrorFaded()
        hintShown = hint != null
    }

    // Wide tablets put the connect steps beside the welcome page instead of behind a link.
    val wide = LocalWindowWidthClass.current.supportsTwoPane
    Box(modifier = if (wide) Modifier.fillMaxSize() else Modifier.fillMaxSize().tabletContentWidth(ReadableWidth)) {
        Row(modifier = Modifier.fillMaxSize()) {
        Column(modifier = if (wide) Modifier.width(WelcomePaneWidth).fillMaxHeight() else Modifier.fillMaxSize()) {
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
                        // The X-H2 stands in for a body with no photo.
                        lastCameraModel = lastCameraModel?.takeIf { cameraDrawable(it) != null } ?: "X-H2",
                        libraryCount = libraryCount,
                        onOpenLibrary = onOpenLibrary,
                        onOpenTransfer = onOpenTransfer,
                        onOpenHowToConnect = { onHowToConnectOpenChange(true) },
                        showWebcam = showWebcam,
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(12.dp))
                Box {
                    PrimaryCTA(label = "Scan USB Camera", busy = scanning, enabled = !scanning, onClick = onSimulateConnect)
                    if (hint != null) {
                        NoCameraHint(
                            power = hint,
                            onDismiss = onScanErrorFaded,
                            onHowToFix = { troubleshootOpen = true },
                            modifier = Modifier.floatAbove(gap = 10.dp),
                        )
                    } else if (scanError != null && !hintShown) {
                        ScanErrorNotice(message = scanError, onFaded = onScanErrorFaded)
                    }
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
        if (wide) {
            Box(Modifier.fillMaxHeight().width(1.dp).background(Border))
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                WelcomeConnectPanel()
            }
        }
        }
        if (howToConnectOpen) {
            HowToConnectScreen(onClose = { onHowToConnectOpenChange(false) })
        }
        if (troubleshootOpen) {
            TroubleshootSheet(onDismiss = { troubleshootOpen = false })
        }
    }
}

private val WelcomePaneWidth = 420.dp
