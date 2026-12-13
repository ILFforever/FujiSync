package com.ilfforever.fujisync.ui.profile

import com.ilfforever.fujisync.ui.theme.TextMuted
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.components.GoldButton
import com.ilfforever.fujisync.ui.profile.components.ProfileSubPage
import com.ilfforever.fujisync.ui.profile.components.SupportHero
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary

private const val BMC_URL = "https://buymeacoffee.com/ilfforever"
private const val DEVELOPER_HANDLE = "ILFforever"
private const val DEVELOPER_URL = "https://github.com/ILFforever"

/** Between TextMuted and TextPrimary, so the note reads as a voice rather than a caption. */
private val SupportBodyText: Color get() = TextMuted

@Composable
fun SupportScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    fun openUrl(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    ProfileSubPage(
        title = null,
        onBack = onBack,
        bottomBar = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GoldButton(label = "Buy me a coffee", onClick = { openUrl(BMC_URL) }, height = 52.dp)
                Spacer(Modifier.height(8.dp))
                Text(text = "Opens buymeacoffee.com in your browser", fontFamily = SansFamily, fontSize = 12.sp, color = TextDim)
            }
        },
    ) {
        Spacer(Modifier.height(12.dp))
        SupportHero(handle = DEVELOPER_HANDLE, onOpenProfile = { openUrl(DEVELOPER_URL) })
        Spacer(Modifier.height(28.dp))
        Text(
            text = "FujiSync is free, and it'll stay that way.",
            fontFamily = SansFamily,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "If you'd like to chip in, thank you. That means a lot to me. If not, telling a friend who shoots Fuji helps just as much.",
            fontFamily = SansFamily,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = SupportBodyText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
    }
}
