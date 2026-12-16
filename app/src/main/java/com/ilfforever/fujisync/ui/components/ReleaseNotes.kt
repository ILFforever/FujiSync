package com.ilfforever.fujisync.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ilfforever.fujisync.ui.theme.SansFamily
import com.ilfforever.fujisync.ui.theme.TextDim
import com.ilfforever.fujisync.ui.theme.TextMuted
import com.ilfforever.fujisync.ui.theme.TextPrimary

private sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Bullet(val text: AnnotatedString) : MdBlock
    data class Paragraph(val text: AnnotatedString) : MdBlock
}

/**
 * GitHub release notes in a [SheetPanel]: each bullet or paragraph is a row with a line
 * between rows, and headings are small labels. Taller notes scroll inside the panel.
 * Supports #/##/### headings, - / * bullets and **bold** spans, which is all the release
 * notes use, so no markdown library is needed.
 */
@Composable
internal fun ReleaseNotes(raw: String, modifier: Modifier = Modifier) {
    val blocks = remember(raw) {
        parseReleaseNotes(raw).let { list ->
            // Drop a leading "What's new" heading: the sheet already has that label.
            val first = list.firstOrNull()
            if (first is MdBlock.Heading && first.text.trim().equals("What's new", ignoreCase = true)) {
                list.drop(1)
            } else {
                list
            }
        }
    }

    SheetPanel(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).verticalScroll(rememberScrollState())) {
            blocks.forEachIndexed { index, block ->
                if (index != 0 && block !is MdBlock.Heading) SheetPanelDivider()
                when (block) {
                    is MdBlock.Heading -> Text(
                        text = block.text,
                        fontFamily = SansFamily,
                        fontSize = 12.sp,
                        color = TextDim,
                        modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = if (index == 0) 8.dp else 16.dp, bottom = 4.dp),
                    )
                    is MdBlock.Bullet -> NoteLine(block.text, TextPrimary)
                    is MdBlock.Paragraph -> NoteLine(block.text, TextMuted)
                }
            }
        }
    }
}

@Composable
private fun NoteLine(text: AnnotatedString, color: Color) {
    Text(
        text = text,
        fontFamily = SansFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = color,
        modifier = Modifier.fillMaxWidth().padding(12.dp),
    )
}

private fun parseReleaseNotes(raw: String): List<MdBlock> {
    val lines = raw.replace("\r\n", "\n").replace("\r", "\n").split("\n")
    val blocks = mutableListOf<MdBlock>()
    val paragraph = StringBuilder()

    fun flushParagraph() {
        val text = paragraph.toString().trim()
        if (text.isNotEmpty()) blocks += MdBlock.Paragraph(inlineMarkdown(text))
        paragraph.setLength(0)
    }

    for (line in lines) {
        val trimmed = line.trim()
        when {
            trimmed.isEmpty() -> flushParagraph()

            trimmed.startsWith("#") -> {
                flushParagraph()
                val level = trimmed.takeWhile { it == '#' }.length.coerceIn(1, 3)
                val text = trimmed.dropWhile { it == '#' }.trim()
                blocks += MdBlock.Heading(level, stripInlineMarkers(text))
            }

            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                flushParagraph()
                blocks += MdBlock.Bullet(inlineMarkdown(trimmed.substring(2).trim()))
            }

            else -> {
                if (paragraph.isNotEmpty()) paragraph.append(' ')
                paragraph.append(trimmed)
            }
        }
    }
    flushParagraph()
    return blocks
}

/** Builds an [AnnotatedString], rendering `**bold**` spans and stripping `` ` `` markers. */
private fun inlineMarkdown(source: String): AnnotatedString = buildAnnotatedString {
    val text = source.replace("`", "")
    var i = 0
    while (i < text.length) {
        if (i + 1 < text.length && text[i] == '*' && text[i + 1] == '*') {
            val end = text.indexOf("**", startIndex = i + 2)
            if (end != -1) {
                pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TextPrimary))
                append(text.substring(i + 2, end))
                pop()
                i = end + 2
                continue
            }
        }
        append(text[i])
        i++
    }
}

/** Removes inline markers from plain heading text. */
private fun stripInlineMarkers(text: String): String =
    text.replace("**", "").replace("`", "")
