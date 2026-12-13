package com.ilfforever.fujisync.ui.library.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

/** How many of the grid's settings the one-line summary carries (DR, Grain, Chrome). */
private const val SUMMARY_COUNT = 3

/**
 * The compact stand-in for the settings grid on cards with no photo: one quiet line,
 * label in muted type and value in primary, joined by middle dots.
 */
@Composable
internal fun LibraryRecipeSummaryLine(
    cells: List<LibrarySettingCell>,
    modifier: Modifier = Modifier,
) {
    val text = buildAnnotatedString {
        cells.take(SUMMARY_COUNT).forEachIndexed { index, cell ->
            if (index > 0) withStyle(SpanStyle(color = TextDim)) { append("  ·  ") }
            withStyle(SpanStyle(color = TextMuted)) { append(cell.label + " ") }
            withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Medium)) { append(cell.value) }
        }
    }
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}
