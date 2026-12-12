package com.ilfforever.fujisync.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/** The film simulation as a quiet, letter-spaced caption. Shared by Library cards and the camera recipe preview. */
@Composable
fun RecipeSimLabel(sim: String, modifier: Modifier = Modifier) {
    Text(
        text = sim.trimEnd('.').uppercase(),
        fontFamily = SansFamily,
        fontSize = 12.sp,
        letterSpacing = 2.4.sp,
        color = TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}
