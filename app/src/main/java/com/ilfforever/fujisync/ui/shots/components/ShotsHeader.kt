package com.ilfforever.fujisync.ui.shots.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.BackChevron
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The 52dp back bar the sub-pages use, with one status word on the right (WATCHING,
 * RECEIVING, NOT CONNECTED) so the page always says whether shots can come in, then the title.
 */
@Composable
internal fun ShotsHeader(
    status: String,
    statusColor: Color,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackChevron(onClick = onClose, modifier = Modifier.clip(RoundedCornerShape(8.dp)))
            Spacer(Modifier.weight(1f))
            Text(
                text = status.uppercase(),
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 2.4.sp,
                color = statusColor,
                modifier = Modifier.padding(end = 4.dp),
            )
        }
        Text(
            text = "Tether shots",
            fontFamily = SansFamily,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = (-0.4).sp,
            color = TextPrimary,
            modifier = Modifier.padding(start = 20.dp, top = 4.dp, bottom = 4.dp),
        )
    }
}
