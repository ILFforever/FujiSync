package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily

/** The round mark on a result: a gold tick when it worked, a rose exclamation mark when it didn't. */
@Composable
internal fun StatusMark(ok: Boolean, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .background(if (ok) Gold else ProblemRose.copy(alpha = 0.16f), CircleShape)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        if (ok) {
            Icon(IconCheck, contentDescription = null, tint = Bg, modifier = Modifier.size(size * 0.56f))
        } else {
            Text(
                text = "!",
                fontFamily = SansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = with(LocalDensity.current) { (size * 0.5f).toSp() },
                color = ProblemRose,
            )
        }
    }
}

/** For something that went wrong. A muted state colour, not a second accent. */
internal val ProblemRose = Color(0xFFC0707D)
