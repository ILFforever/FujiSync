package com.ilfforever.fujisync.ui.disclaimer.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.BrandTitle
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.splash.SplashSlot
import com.ilfforever.fujisync.ui.splash.splashTarget
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/** The terms page's heading: label, the brand title the splash lands on, and one line under it. */
@Composable
internal fun DisclaimerIntro(
    firstBoot: Boolean,
    handoffPriority: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SectionLabel(text = "Before you use")
        BrandTitle(modifier = Modifier.splashTarget(SplashSlot.Title, handoffPriority))
        Text(
            text = if (firstBoot) {
                "Four things to know first. You can read them again in Profile."
            } else {
                "The four things you agreed to when you first opened FujiSync."
            },
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = TextMuted,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}
