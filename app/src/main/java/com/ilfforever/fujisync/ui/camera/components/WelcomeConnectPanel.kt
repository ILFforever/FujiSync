package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.SectionLabel
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/**
 * The connect steps, laid open beside the welcome page on wide tablets. On a phone they
 * live behind the How to connect page; a tablet has the room to show them outright, so
 * the three steps are in view before the first scan.
 */
@Composable
internal fun WelcomeConnectPanel(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 28.dp),
    ) {
        SectionLabel("HOW TO CONNECT")
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Three steps,\nthen scan.",
            fontFamily = SansFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            lineHeight = 38.sp,
            color = TextPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Do these in order. Nothing is read until you tap Scan USB Camera.",
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = TextMuted,
        )
        Spacer(Modifier.height(24.dp))
        ConnectStepsPanel()
    }
}
