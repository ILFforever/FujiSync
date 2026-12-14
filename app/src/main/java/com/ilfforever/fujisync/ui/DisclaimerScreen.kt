package com.ilfforever.fujisync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.ilfforever.fujisync.ui.adaptive.LocalWindowWidthClass
import com.ilfforever.fujisync.ui.adaptive.WideContentWidth
import com.ilfforever.fujisync.ui.adaptive.tabletContentWidth
import com.ilfforever.fujisync.ui.components.Wordmark
import com.ilfforever.fujisync.ui.disclaimer.components.DisclaimerFooter
import com.ilfforever.fujisync.ui.disclaimer.components.DisclaimerIntro
import com.ilfforever.fujisync.ui.disclaimer.components.DisclaimerRow
import com.ilfforever.fujisync.ui.disclaimer.components.DisclaimerSections
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.PanelLow
import kotlinx.coroutines.delay

private const val COOLDOWN_SECONDS = 5
const val DisclaimerAcceptLabel = "I understand"

/** The splash lands its mark and name here on first boot, over the welcome card's. */
private const val HANDOFF_PRIORITY = 1

/**
 * The four disclaimer points as plain rows that open to their full wording. On first boot it
 * waits [COOLDOWN_SECONDS] before the button works; from Profile and About it opens with a
 * Close button and no wait.
 */
@Composable
fun DisclaimerScreen(
    onAccept: () -> Unit,
    actionLabel: String = DisclaimerAcceptLabel,
    showCooldown: Boolean = actionLabel == DisclaimerAcceptLabel,
) {
    var secondsLeft by remember { mutableIntStateOf(if (showCooldown) COOLDOWN_SECONDS else 0) }
    var openIndex by rememberSaveable { mutableIntStateOf(0) }

    if (showCooldown) {
        LaunchedEffect(Unit) {
            while (secondsLeft > 0) {
                delay(1000L)
                secondsLeft--
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .tabletContentWidth(WideContentWidth),
    ) {
        // Same spot as the app's top bar, so the splash mark lands in one place either way.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .height(28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Wordmark(handoffPriority = HANDOFF_PRIORITY)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            val rows: @Composable (Modifier) -> Unit = { modifier ->
                Column(
                    modifier = modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(PanelLow),
                    verticalArrangement = Arrangement.Top,
                ) {
                    DisclaimerSections.forEachIndexed { index, section ->
                        DisclaimerRow(
                            section = section,
                            open = openIndex == index,
                            isFirst = index == 0,
                            onClick = { openIndex = if (openIndex == index) -1 else index },
                        )
                    }
                }
            }
            if (LocalWindowWidthClass.current.supportsTwoPane) {
                // Wide tablets: the heading on the left, the four rows beside it.
                Row(
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(40.dp),
                ) {
                    DisclaimerIntro(
                        firstBoot = showCooldown,
                        handoffPriority = HANDOFF_PRIORITY,
                        modifier = Modifier.weight(1f).padding(top = 6.dp),
                    )
                    rows(Modifier.weight(1.3f))
                }
            } else {
                DisclaimerIntro(
                    firstBoot = showCooldown,
                    handoffPriority = HANDOFF_PRIORITY,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 18.dp),
                )
                rows(Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 24.dp).fillMaxWidth())
            }
            Spacer(Modifier.height(8.dp))
        }
        DisclaimerFooter(
            label = actionLabel,
            secondsLeft = secondsLeft,
            showFinePrint = showCooldown,
            onAccept = onAccept,
        )
    }
}
