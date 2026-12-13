package com.ilfforever.fujisync.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.BrandMark
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.nav.RailCameraFoot
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val RailWidth = 96.dp
private val RailTabHeight = 76.dp

/** The active tab opens into the page, so its left corners round and its right edge runs flush. */
private val RailTabShape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)

/**
 * Vertical navigation for tablets, replacing [AppTabBar]. The rail is a lifted panel; the
 * active tab takes the page colour, so it reads as the open edge of the page beside it
 * rather than a highlighted button. The camera's state sits at the foot, since tablets drop
 * the phone's top bar.
 */
@Composable
internal fun AppNavRail(
    tab: AppTab,
    onTabChange: (AppTab) -> Unit,
    connected: Boolean,
    cameraModel: String,
    onReconnect: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val tabs = appTabs()

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(RailWidth)
            .background(PanelLow)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(RailTabHeight),
            contentAlignment = Alignment.Center,
        ) {
            BrandMark(size = 20.dp)
        }

        tabs.forEach { t ->
            val active = tab == t.id
            val iconTint by animateColorAsState(
                targetValue = if (active) Gold else TextMuted,
                animationSpec = tween(160),
                label = "rail-icon",
            )
            val labelTint by animateColorAsState(
                targetValue = if (active) TextPrimary else TextMuted,
                animationSpec = tween(160),
                label = "rail-label",
            )
            val fill by animateColorAsState(
                targetValue = if (active) Bg else Color.Transparent,
                animationSpec = tween(160),
                label = "rail-fill",
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(RailTabHeight)
                    .padding(start = 10.dp)
                    .clip(RailTabShape)
                    .background(fill)
                    .clickable {
                        if (tab != t.id) {
                            FujiHaptics.perform(context, view, FujiHapticEffect.Selection)
                        }
                        onTabChange(t.id)
                    }
                    .padding(end = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = t.icon,
                    contentDescription = t.label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    text = t.label,
                    fontFamily = MonoFamily,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 9.sp,
                    letterSpacing = 1.4.sp,
                    color = labelTint,
                )
            }
        }

        Spacer(Modifier.weight(1f))

        RailCameraFoot(
            connected = connected,
            cameraModel = cameraModel,
            onReconnect = onReconnect,
        )
    }
}
