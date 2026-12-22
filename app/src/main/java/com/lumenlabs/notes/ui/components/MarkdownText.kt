package com.lumenlabs.notes.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.lumenlabs.notes.ui.theme.LumenSeed

@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = Int.MAX_VALUE,
    highlight: String = ""
) {
    val annotated = buildAnnotatedString {
        val lines = text.split("\n")
        lines.forEachIndexed { index, rawLine ->
            val heading = MarkdownParser.isHeading(rawLine)
            val line = MarkdownParser.stripLinePrefix(rawLine)
            for (span in MarkdownParser.parseInline(line)) {
                when (span.style) {
                    MdStyle.BOLD -> withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = color)) { append(span.text) }
                    MdStyle.ITALIC -> withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = color)) { append(span.text) }
                    MdStyle.STRIKE -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough, color = color)) { append(span.text) }
                    MdStyle.CODE -> withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = LumenSeed, background = color.copy(alpha = 0.08f))) { append(span.text) }
                    MdStyle.PLAIN -> if (heading) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = color)) { append(span.text) }
                    } else {
                        append(span.text)
                    }
                }
            }
            if (index < lines.lastIndex) append("\n")
        }
    }
    val finalText = if (highlight.isBlank()) {
        annotated
    } else {
        buildAnnotatedString {
            append(annotated)
            val needle = highlight.lowercase()
            var from = 0
            while (true) {
                val idx = annotated.text.lowercase().indexOf(needle, from)
                if (idx < 0) break
                addStyle(
                    SpanStyle(
                        background = LumenSeed.copy(alpha = 0.35f),
                        fontWeight = FontWeight.Bold
                    ),
                    idx,
                    idx + highlight.length
                )
                from = idx + highlight.length
            }
        }
    }
    Text(
        text = finalText,
        modifier = modifier,
        style = style,
        color = color,
        maxLines = maxLines
    )
}
