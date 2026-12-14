package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconCheck
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.PrimaryCTA
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary
import kotlinx.coroutines.delay

/** The tick and set name shown after Compose a set saves. */
@Composable
internal fun ComposeSetSaved(setLabel: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    var scaleTarget by remember { mutableStateOf(0f) }
    val checkScale by animateFloatAsState(
        targetValue = scaleTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "check-scale",
    )
    var contentVisible by remember { mutableStateOf(false) }
    val contentAlpha by animateFloatAsState(
        targetValue = if (contentVisible) 1f else 0f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "saved-content-alpha",
    )

    LaunchedEffect(Unit) {
        scaleTarget = 1f
        delay(180)
        contentVisible = true
        delay(40)
        FujiHaptics.perform(context, view, FujiHapticEffect.SoftSuccess)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp)
            .padding(top = 36.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .scale(checkScale)
                .clip(CircleShape)
                .background(Gold),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = IconCheck,
                contentDescription = null,
                tint = Bg,
                modifier = Modifier.size(32.dp),
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "SET SAVED",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            color = TextDim.copy(alpha = contentAlpha),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = setLabel,
            fontFamily = SansFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            letterSpacing = 0.2.sp,
            color = TextPrimary.copy(alpha = contentAlpha),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Text(
                text = "Find it in",
                fontFamily = SansFamily,
                fontSize = 13.sp,
                color = TextMuted.copy(alpha = contentAlpha),
            )
            Text(
                text = "CAMERA",
                fontFamily = MonoFamily,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                color = Gold.copy(alpha = contentAlpha),
            )
            Icon(
                imageVector = IconChevronRight,
                contentDescription = null,
                tint = TextDim.copy(alpha = contentAlpha),
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = "RESTORE SETS",
                fontFamily = MonoFamily,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                color = Gold.copy(alpha = contentAlpha),
            )
        }

        Spacer(Modifier.height(32.dp))

        PrimaryCTA(
            label = "Done",
            onClick = onDone,
            enabled = contentVisible,
        )
    }
}
