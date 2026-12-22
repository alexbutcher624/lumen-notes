package com.lumenlabs.notes.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import

private val BoldPattern = Regex("\\*\\*(.+?)\\*\\*")
private val ItalicPattern = Regex("(?<!\\*)\\*(?!\\*)(.+?)(?<!\\*)\\*(?!\\*)")
private val StrikePattern = Regex("~~(.+?)~~")
private val CodePattern = Regex("`(.+?)`")

fun buildMarkdown(text: String, base: Color): AnnotatedString = buildAnnotatedString {
    val lines = text.split("\n")
    lines.forEachIndexed { index, line ->
        var remaining = line
        var isHeading = false
        if (remaining.startsWith("# ")) {
            isHeading = true
            remaining = remaining.removePrefix("# ")
        } else if (remaining.startsWith("- ")) {
            remaining = "• " + remaining.removePrefix("- ")
        }
        if (isHeading) {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = base)) {
                append(remaining)
            }
        } else {
            appendInlineMarkdown(remaining, base)
        }
        if (index < lines.lastIndex) append("\n")
    }
}

private fun androidx.compose.ui.text.AnnotatedString.Builder.appendInlineMarkdown(
    text: String,
    base: Color
) {
    val combined = Regex("(${BoldPattern.pattern}|${ItalicPattern.pattern}|${StrikePattern.pattern}|${CodePattern.pattern})")
    var cursor = 0
    for (match in combined.findAll(text)) {
        if (match.range.first > cursor) {
            append(text.substring(cursor, match.range.first))
        }
        val value = match.value
        when {
            value.startsWith("**") -> withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = base)) {
                append(value.removeSurrounding("**"))
            }
            value.startsWith("~~") -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough, color = base)) {
                append(value.removeSurrounding("~~"))
            }
            value.startsWith("`") -> withStyle(
                SpanStyle(
                    fontWeight = FontWeight.Medium,
                    color = MaterialThemeColorFallback,
                    background = base.copy(alpha = 0.08f)
                )
            ) {
                append(value.removeSurrounding("`"))
            }
            else -> withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = base)) {
                append(value.removeSurrounding("*"))
            }
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) append(text.substring(cursor))
}

private val MaterialThemeColorFallback: Color get() = Color(0xFF7C6CF0)

@Composable
fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = Int.MAX_VALUE
) {
    Text(
        text = buildMarkdown(text, color),
        modifier = modifier,
        style = style,
        maxLines = maxLines
    )
}
