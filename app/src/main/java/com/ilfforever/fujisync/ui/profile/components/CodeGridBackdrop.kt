package com.ilfforever.fujisync.ui.profile.components

import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.Gold
import com.ilfforever.fujisync.ui.theme.MonoFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextPrimary
import kotlin.random.Random

/** Fragments of PTP traffic and code, scattered on the grid like a terminal left running. */
private val CodeSnippets = listOf(
    "0x1001", "0x1002", "0x1014", "0x1015", "0x100E", "0xD18C", "0x5005", "0xD185",
    "GetDeviceInfo", "OpenSession", "GetDevicePropValue", "SetDevicePropValue",
    "FF 00 3A 1C", "10 00 00 00", "0C 00 02 00", "AA 55 0F F0",
    "ptp::send()", "slot = C1..C7", "val ok = write(c1)", "if (!ok) retry()",
    "// recipe", "{ }", "=> 0x2001", "0x2001 OK", "mutex.lock()", "usb.bulkOut",
    "D 400", "WB 5500K", "grain: weak", "chrome: strong",
)

private const val GridDp = 28
private const val Seed = 7

/**
 * Decoration for developer-only screens: a faint grid with small monospace code and hex
 * strings dropped into its cells, fading toward the bottom so content stays readable.
 * Everything is drawn from the theme tokens, so it follows Light, Dark and AMOLED.
 */
fun Modifier.codeGridBackdrop(): Modifier = composed {
    val measurer = rememberTextMeasurer()
    val style = remember { TextStyle(fontFamily = MonoFamily, fontSize = 9.sp) }
    drawBehind {
        val cell = GridDp.dp.toPx()
        val lineColor = TextPrimary.copy(alpha = 0.06f)

        var x = 0f
        while (x <= size.width) {
            drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += cell
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += cell
        }

        val random = Random(Seed)
        val rows = (size.height / cell).toInt()
        val cols = (size.width / cell).toInt()
        for (row in 0 until rows) {
            if (random.nextFloat() > 0.6f) continue
            val text = CodeSnippets[random.nextInt(CodeSnippets.size)]
            val col = random.nextInt(maxOf(cols - 2, 1))
            val fade = 1f - 0.75f * (row.toFloat() / rows)
            val tint = if (random.nextFloat() < 0.18f) Gold.copy(alpha = 0.34f * fade) else TextDim.copy(alpha = 0.55f * fade)
            val layout = measurer.measure(text, style.copy(color = tint))
            val left = col * cell + 4.dp.toPx()
            if (left + layout.size.width > size.width) continue
            drawText(layout, topLeft = Offset(left, row * cell + (cell - layout.size.height) / 2f))
        }
    }
}
