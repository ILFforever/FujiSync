package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.components.PanelButton
import com.ilfforever.fujisync.ui.components.PopupSheet
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow

private val Topics = listOf(
    TroubleshootTopic(
        "What is normal while connected",
        listOf(
            "Camera screen goes black" to "In USB RAW CONV. mode the camera turns its display off. This is normal and needed.",
            "Phone does not charge" to "The camera draws power from the cable, so your phone won't charge while connected.",
            "Status light blinks" to "A blinking light means the camera is in PTP mode and ready. A solid or off light means it isn't.",
        ),
    ),
    TroubleshootTopic(
        "Set the USB mode",
        listOf("On the camera" to "Set Up → Connection Setting → USB RAW CONV./BACKUP RESTORE."),
    ),
    TroubleshootTopic(
        "Check the cable",
        listOf(
            "Use a data cable" to "Charge-only USB-C cables don't carry PTP data. Most cables labelled data work.",
            "Connect directly" to "Adapters or hubs between phone and camera usually block the connection.",
        ),
    ),
    TroubleshootTopic(
        "No prompt on the phone",
        listOf("Replug after a restart" to "Turn the camera off and unplug the cable. Turn it on, then plug it back in."),
    ),
    TroubleshootTopic(
        "Which cameras work",
        listOf("Fujifilm X-series" to "X-H2, X-H2S, X-T5, X-S20, X100VI, X-T50 and others with USB RAW CONV. in their menu."),
    ),
    TroubleshootTopic(
        "Camera frozen",
        listOf("Black screen and blinking light" to "If this stays after you unplug the cable, take the battery out to reset the camera."),
    ),
)

/** USB connection help as short rows that open, one at a time. */
@Composable
internal fun TroubleshootSheet(onDismiss: () -> Unit) {
    var openIndex by remember { mutableIntStateOf(-1) }
    val context = LocalContext.current
    val view = LocalView.current
    PopupSheet(
        label = "Troubleshoot",
        onDismiss = onDismiss,
        title = "USB connection",
        line = "If the camera does not show up, start here.",
    ) { sheet ->
        Column(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(PanelLow)
                .padding(4.dp),
        ) {
            Topics.forEachIndexed { i, topic ->
                if (i > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Border))
                TroubleshootTopicRow(
                    topic = topic,
                    open = openIndex == i,
                    onToggle = {
                        FujiHaptics.perform(context, view, FujiHapticEffect.SoftSelection)
                        openIndex = if (openIndex == i) -1 else i
                    },
                )
            }
        }
        PanelButton(
            label = "Done",
            onClick = { sheet.dismiss() },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        )
    }
}
