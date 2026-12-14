package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.adaptive.LocalInDetailPane
import com.ilfforever.fujisync.ui.adaptive.WideContentWidth
import com.ilfforever.fujisync.ui.adaptive.tabletContentWidth
import com.ilfforever.fujisync.ui.components.BackChevron
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The frame every Profile sub-page shares: a 52dp back bar, a large sentence-case title, a
 * scrolling body, and an optional bar pinned to the bottom (Support's button, for one).
 * [title] null leaves the back bar alone, for pages that lead with something else.
 */
@Composable
internal fun ProfileSubPage(
    title: String?,
    onBack: () -> Unit,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .tabletContentWidth(WideContentWidth),
        ) {
            if (LocalInDetailPane.current) {
                // Beside the Profile menu on a tablet: no back arrow, just room above the title.
                Spacer(Modifier.height(24.dp))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BackChevron(onClick = onBack, modifier = Modifier.clip(RoundedCornerShape(8.dp)))
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        fontFamily = SansFamily,
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        letterSpacing = (-0.4).sp,
                        color = TextPrimary,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp),
                    )
                }
                content()
                Spacer(Modifier.height(32.dp))
            }
            if (bottomBar != null) {
                Box(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)) {
                    bottomBar()
                }
            }
        }
    }
}

/** A group heading on a Profile sub-page, with the space above and below it. */
@Composable
internal fun ProfileGroupLabel(text: String) {
    SectionLabel(text = text, modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 10.dp))
}

/** A hairline between rows in a panel, inset from the left. */
@Composable
internal fun ProfileInsetDivider(start: Int = 16) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = start.dp)
            .height(1.dp)
            .background(Border),
    )
}
