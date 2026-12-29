package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.haptics.FujiHapticEffect
import com.ilfforever.fujisync.ui.haptics.FujiHaptics
import com.ilfforever.fujisync.ui.theme.Danger
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextMuted

/**
 * The confirm popup for a step that can't be taken back: a small label, the thing in
 * question as the title, one plain note, then the button. Red for a delete; a gold
 * [confirmColor] draws the app's usual gold button instead.
 *
 * [onConfirm] runs once the popup has slid away, then [onDismiss], as before.
 */
@Composable
fun DeleteConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String = "Delete",
    eyebrow: String = "Delete",
    confirmColor: Color = Danger,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var confirmed by remember { mutableStateOf(false) }

    PopupSheet(
        label = eyebrow,
        title = title,
        onDismiss = {
            if (confirmed) onConfirm()
            onDismiss()
        },
    ) { sheet ->
        fun confirm() {
            if (confirmed) return
            confirmed = true
            FujiHaptics.perform(context, view, FujiHapticEffect.Confirm)
            sheet.dismiss(playHaptic = false)
        }
        Text(
            text = body,
            fontFamily = SansFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp),
        )
        Spacer(Modifier.height(20.dp))
        if (confirmColor == Gold) {
            PrimaryCTA(label = confirmLabel, onClick = ::confirm)
        } else {
            TintedButton(label = confirmLabel, color = confirmColor, onClick = ::confirm)
        }
    }
}

/** A full-width button filled with a faint wash of [color], for a red delete. */
@Composable
private fun TintedButton(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = SansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            letterSpacing = 2.4.sp,
            color = color,
        )
    }
}
