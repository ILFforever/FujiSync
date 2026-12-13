package com.ilfforever.fujisync.ui.camera.components

import android.animation.ValueAnimator
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.PanelLow

private val AnimationShape = RoundedCornerShape(16.dp)

/**
 * The three connect steps acted out on one stage and filmed like a short demo, looping: push
 * in on the camera's rear screen as the menu is set to USB RAW CONV./BACKUP RESTORE, back out
 * to a wide shot as the cable goes from phone to camera and clicks home, then in on the phone
 * as Scan USB Camera is tapped and then OK on the Android USB prompt. A step track above and a
 * caption below follow the same clock. With system animations off it holds the finished frame instead.
 */
@Composable
internal fun ConnectStepsAnimation(modifier: Modifier = Modifier) {
    val motion = remember { ValueAnimator.areAnimatorsEnabled() }
    val clock: State<Float> = if (motion) {
        rememberInfiniteTransition(label = "connect-steps").animateFloat(
            initialValue = 0f,
            targetValue = ConnectTimeline.LOOP_MS.toFloat(),
            animationSpec = infiniteRepeatable(tween(ConnectTimeline.LOOP_MS, easing = LinearEasing), RepeatMode.Restart),
            label = "connect-steps-clock",
        )
    } else {
        remember { mutableFloatStateOf(ConnectTimeline.STATIC_FRAME) }
    }
    // Only these three recompose, and only when they change; everything else reads the clock
    // while drawing.
    val step by remember { derivedStateOf { ConnectTimeline.stepAt(clock.value) } }
    val caption by remember { derivedStateOf { ConnectTimeline.captionAt(clock.value) } }
    val menuDepth by remember { derivedStateOf { ConnectTimeline.menuDepth(clock.value) } }
    val time = remember { { clock.value } }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AnimationShape)
            .background(PanelLow)
            .border(1.dp, Border, AnimationShape)
            .semantics {
                contentDescription = "Animation: on the camera, Set Up, Connection Setting, USB RAW CONV./BACKUP RESTORE; " +
                    "connect the phone to the camera with a USB-C cable; in FujiSync tap Scan USB Camera, then tap OK on the phone's USB prompt."
            },
    ) {
        ConnectStepTrack(time = time, current = step, modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp))
        Spacer(Modifier.height(10.dp))
        ConnectStage(time = time)
        Spacer(Modifier.height(10.dp))
        ConnectCaption(phase = caption, menuDepth = menuDepth, modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp))
    }
}
