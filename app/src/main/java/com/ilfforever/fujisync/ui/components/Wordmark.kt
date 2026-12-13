package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.splash.SplashSlot
import com.ilfforever.fujisync.ui.splash.splashReveal
import com.ilfforever.fujisync.ui.splash.splashTarget
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The top bar wordmark: the mark, then FUJISYNC with a gold full stop.
 *
 * Pass [handoffPriority] where the splash screen should land its mark here; the highest priority
 * on screen wins. The name then fades in once the splash has handed over.
 */
@Composable
fun Wordmark(compact: Boolean = false, handoffPriority: Int? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BrandMark(
            size = 14.dp,
            modifier = if (handoffPriority != null) Modifier.splashTarget(SplashSlot.Mark, handoffPriority) else Modifier,
        )
        // The nav rail is only 96dp wide, so it shows the mark alone.
        if (!compact) {
            Spacer(Modifier.width(8.dp))
            Row(modifier = if (handoffPriority != null) Modifier.splashReveal() else Modifier) {
                Text(
                    text = "FUJISYNC",
                    fontFamily = MonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    letterSpacing = 1.1.sp,
                    color = TextPrimary,
                )
                Text(
                    text = ".",
                    fontFamily = MonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = Gold,
                )
            }
        }
    }
}
