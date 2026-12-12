package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.IconChevronRight
import com.ilfforever.fujisync.ui.components.IconFolder
import com.ilfforever.fujisync.ui.components.IconTransfer
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.Border
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.PanelLow
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

private val HeroShape = RoundedCornerShape(16.dp)

/**
 * Later visits with no camera plugged in: a smaller welcome, shortcuts to what works
 * without a camera, and the connect steps folded under one row.
 */
@Composable
internal fun WelcomeShortcuts(
    lastCameraDrawable: Int?,
    libraryCount: Int,
    onOpenLibrary: () -> Unit,
    onOpenTransfer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var stepsOpen by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
                .clip(HeroShape)
                .background(PanelLow)
                .border(1.dp, Border, HeroShape),
        ) {
            WelcomeCameraShade(
                drawable = lastCameraDrawable,
                width = 250.dp,
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = 56.dp, y = 8.dp),
            )
            WelcomeTitle(
                body = "Plug in your camera to read its C1 to C7 slots.",
                bodyWidth = 190.dp,
                modifier = Modifier.padding(18.dp),
            )
        }

        SectionLabel(text = "Without a camera", modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ShortcutTile(
                icon = IconFolder,
                title = "Library",
                hint = if (libraryCount == 1) "1 recipe" else "$libraryCount recipes",
                onClick = onOpenLibrary,
                modifier = Modifier.weight(1f),
            )
            ShortcutTile(
                icon = IconTransfer,
                title = "Transfer",
                hint = "Bring in a recipe",
                onClick = onOpenTransfer,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PanelLow)
                .clickable(onClickLabel = if (stepsOpen) "Hide the steps" else "Show the steps") { stepsOpen = !stepsOpen }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "How to connect",
                fontFamily = SansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(text = "${ConnectSteps.size} steps", fontFamily = SansFamily, fontSize = 12.sp, color = TextDim)
            Icon(
                IconChevronRight,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(14.dp).rotate(if (stepsOpen) 90f else 0f),
            )
        }
        AnimatedVisibility(visible = stepsOpen) {
            ConnectStepsPanel(modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ShortcutTile(
    icon: ImageVector,
    title: String,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PanelLow)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
        Column {
            Text(text = title, fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp, color = TextPrimary)
            Text(text = hint, fontFamily = SansFamily, fontSize = 12.sp, lineHeight = 17.sp, color = TextDim)
        }
    }
}
