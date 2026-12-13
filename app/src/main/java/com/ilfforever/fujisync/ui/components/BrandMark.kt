package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import com.ilfforever.fujisync.ui.theme.Bg
import com.ilfforever.fujisync.ui.theme.Gold

/**
 * The app's mark, flat: a gold square, a cutout ring in the background colour and a gold centre.
 * Every part scales with [size], so the 14dp top bar mark and the large splash mark match.
 */
@Composable
fun BrandMark(size: Dp, modifier: Modifier = Modifier) {
    val unit = size / 14f
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(unit * 2f))
                .background(Gold),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(unit * 3f)
                .clip(RoundedCornerShape(unit))
                .background(Bg),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(unit * 5f)
                .background(Gold),
        )
    }
}
