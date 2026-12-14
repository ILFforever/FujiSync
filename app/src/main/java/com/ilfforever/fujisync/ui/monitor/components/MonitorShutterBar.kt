package com.ilfforever.fujisync.ui.monitor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.ControlBg
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val RecordRed = Color(0xFFE03A3A)

/**
 * Shutter / Movie Rec and AF-ON controls for USB tether mode.
 * Arranged horizontally in portrait (under the viewfinder) or vertically in landscape (right edge).
 */
@Composable
internal fun MonitorShutterBar(
    movieMode: Boolean,
    isRecording: Boolean,
    recordingElapsed: String?,
    onShutter: () -> Unit,
    onToggleRecord: () -> Unit,
    onAf: () -> Unit,
    vertical: Boolean = false,
    onDark: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val afBg = if (onDark) Color.Black.copy(alpha = 0.55f) else ControlBg
    val afBorder = if (onDark) Color.White.copy(alpha = 0.35f) else Border
    val afText = if (onDark) Color.White else TextPrimary
    val ringColor = if (onDark) Color.White else TextPrimary

    val afButton = @Composable {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(afBg)
                .border(1.dp, afBorder, CircleShape)
                .clickable(onClickLabel = "Autofocus", onClick = onAf),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "AF",
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = afText,
            )
        }
    }

    val captureButton = @Composable {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .border(3.dp, ringColor, CircleShape)
                .clickable(
                    onClickLabel = when {
                        movieMode && isRecording -> "Stop recording"
                        movieMode -> "Start recording"
                        else -> "Take photo"
                    },
                    onClick = if (movieMode) onToggleRecord else onShutter,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (movieMode) {
                Box(
                    modifier = Modifier
                        .size(if (isRecording) 24.dp else 48.dp)
                        .clip(if (isRecording) RoundedCornerShape(6.dp) else CircleShape)
                        .background(RecordRed),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(ringColor),
                )
            }
        }
    }

    if (vertical) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            afButton()
            captureButton()
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (isRecording && recordingElapsed != null) {
                RecordingBadge(elapsed = recordingElapsed)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                afButton()
                captureButton()
                // Symmetric spacer so the shutter button stays dead center.
                Box(modifier = Modifier.size(44.dp))
            }
        }
    }
}

@Composable
internal fun RecordingBadge(elapsed: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(RecordRed))
        Text(
            text = "REC $elapsed",
            fontFamily = MonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = Color.White,
        )
    }
}
