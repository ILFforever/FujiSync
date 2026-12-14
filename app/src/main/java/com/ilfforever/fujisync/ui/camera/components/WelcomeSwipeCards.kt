package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val CardShape = RoundedCornerShape(16.dp)

/**
 * First boot, before any camera has been read: a welcome card, then one card per
 * connect step, swiped sideways with the next card peeking in.
 */
@Composable
internal fun WelcomeSwipeCards(modifier: Modifier = Modifier) {
    val pageCount = ConnectSteps.size + 1
    val pagerState = rememberPagerState { pageCount }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(40.dp).padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionLabel(text = "Getting started")
            SectionLabel(text = "${pagerState.currentPage + 1} / $pageCount")
        }
        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fixed(300.dp),
            pageSpacing = 10.dp,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
            modifier = Modifier.fillMaxWidth().height(380.dp),
        ) { page ->
            if (page == 0) WelcomeCard() else StepCard(ConnectSteps[page - 1])
        }
    }
}

@Composable
private fun WelcomeCard() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CardShape)
            .background(PanelLow)
            .border(1.dp, Border, CardShape),
    ) {
        WelcomeCameraShade(
            drawable = null,
            width = 300.dp,
            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 60.dp, y = 10.dp),
        )
        WelcomeTitle(
            body = "Your camera's custom slot recipes, on your phone. Swipe for how to connect.",
            modifier = Modifier.padding(20.dp),
        )
    }
}

@Composable
private fun StepCard(step: ConnectStepUi) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(CardShape)
            .background(PanelLow)
            .border(1.dp, Border, CardShape)
            .padding(20.dp),
    ) {
        Text(text = step.number, fontFamily = MonoFamily, fontWeight = FontWeight.Medium, fontSize = 56.sp, lineHeight = 60.sp, color = Gold)
        Spacer(Modifier.weight(1f))
        Text(text = step.title, fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp, color = TextPrimary)
        Spacer(Modifier.height(8.dp))
        Text(text = step.body, fontFamily = SansFamily, fontSize = 14.sp, lineHeight = 21.sp, color = TextMuted)
        Spacer(Modifier.height(40.dp))
    }
}
