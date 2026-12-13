package com.ilfforever.fujisync.ui.camera.components

import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily

/** Rows of the camera's SET UP page, as an X-H2 shows them. */
private val SetUpRows = listOf(
    "USER SETTING",
    "SOUND SET-UP",
    "SCREEN SET-UP",
    "BUTTON/DIAL SETTING",
    "POWER MANAGEMENT",
    "SAVE DATA SET-UP",
    "CONNECTION SETTING",
)

/** Rows of SELECT CONNECTION SETTING. Row 5 is the one FujiSync needs. */
private val ConnectionRows = listOf(
    "UNIVERSAL SETTING",
    "USB CARD READER",
    "USB TETHER SHOOTING AUTO",
    "USB TETHER SHOOTING FIXED",
    "USB RAW CONV./BACKUP RESTORE",
    "USB WEBCAM",
    "NOT CREATED",
    "NOT CREATED",
)

/** Rows 7 and 8 are empty slots on the camera and show greyed out. */
internal const val FIRST_EMPTY_CONNECTION_ROW = 6

/**
 * Every word drawn inside the scene, laid out once per size in drawWithCache. Sizes are for the
 * close-up framings (the rear screen at [ConnectStageGeometry.lcdZoom], the prompt at
 * [ConnectStageGeometry.promptZoom]), where they land at exactly this size on screen. They are
 * divided by the font scale: this is a drawing, so its words keep their proportions.
 */
internal class ConnectStageText(measurer: TextMeasurer, fontScale: Float, g: ConnectStageGeometry) {
    private val k = 1f / fontScale
    private val menu = TextStyle(fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = (9f * k).sp, letterSpacing = 0.3.sp)
    private val menuSmall = TextStyle(fontFamily = SansFamily, fontWeight = FontWeight.Medium, fontSize = (7f * k).sp, letterSpacing = 0.5.sp)
    private val tab = TextStyle(fontFamily = SansFamily, fontWeight = FontWeight.Bold, fontSize = (7f * k).sp)
    private val title = TextStyle(fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = (8.5f * k).sp, lineHeight = (11f * k).sp)
    private val body = TextStyle(fontFamily = SansFamily, fontSize = (6.8f * k).sp, lineHeight = (9f * k).sp)
    private val scan = TextStyle(fontFamily = SansFamily, fontWeight = FontWeight.Bold, fontSize = (6.5f * k).sp, letterSpacing = 1.2.sp)
    private val button = TextStyle(fontFamily = SansFamily, fontWeight = FontWeight.SemiBold, fontSize = (7.5f * k).sp, letterSpacing = 0.5.sp)

    val setUpRows: Array<TextLayoutResult> = SetUpRows.map { measurer.measure(it, menu) }.toTypedArray()
    val connectionRows: Array<TextLayoutResult> = ConnectionRows.map { measurer.measure(it, menu) }.toTypedArray()
    val numbers: Array<TextLayoutResult> = Array(ConnectionRows.size) { measurer.measure("${it + 1}:", menu) }
    val setUpTitle: TextLayoutResult = measurer.measure("SET UP", menu)
    val connectionTitle: TextLayoutResult = measurer.measure("SELECT CONNECTION SETTING", menu)
    val pageCount: TextLayoutResult = measurer.measure("1/2", menu)
    val back: TextLayoutResult = measurer.measure("BACK", menuSmall)
    val exit: TextLayoutResult = measurer.measure("EXIT", menuSmall)
    val tabIq: TextLayoutResult = measurer.measure("I.Q.", tab)
    val tabAf: TextLayoutResult = measurer.measure("AF", tab)
    val tabMy: TextLayoutResult = measurer.measure("MY", tab)

    // The Android USB prompt, wrapped to the card as it appears in the close-up.
    private val promptInner = (g.promptCard.width * g.promptZoom - g.px(PROMPT_PAD_DP) * 2).toInt().coerceAtLeast(1)
    val promptTitle: TextLayoutResult = measurer.measure(
        "Allow FujiSync to access X-H2?",
        title,
        constraints = Constraints(maxWidth = promptInner),
    )
    val promptAlways: TextLayoutResult = measurer.measure(
        "Always open FujiSync when X-H2 is connected",
        body,
        constraints = Constraints(maxWidth = (promptInner - g.px(14f).toInt()).coerceAtLeast(1)),
    )
    val cancel: TextLayoutResult = measurer.measure("CANCEL", button)

    /** FujiSync's Scan button, sized for the close-up on it ([ConnectStageGeometry.appZoom]). */
    val scanLabel: TextLayoutResult = measurer.measure("SCAN USB CAMERA", scan)
    val ok: TextLayoutResult = measurer.measure("OK", button)

    companion object {
        /** Inner padding of the prompt card, in close-up dp. */
        const val PROMPT_PAD_DP = 10f
    }
}
