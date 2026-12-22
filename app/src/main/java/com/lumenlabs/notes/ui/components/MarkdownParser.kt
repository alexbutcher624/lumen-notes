package com.lumenlabs.notes.ui.components

enum class MdStyle { PLAIN, BOLD, ITALIC, STRIKE, CODE }

data class MdSpan(val text: String, val style: MdStyle = MdStyle.PLAIN)

object MarkdownParser {
    private val inlinePattern =
        Regex("(\\*\\*.+?\\*\\*|~~.+?~~|`[^`]+`|(?<!\\*)\\*(?!\\*)(.+?)(?<!\\*)\\*(?!\\*))")

    fun parseInline(text: String): List<MdSpan> {
        val spans = mutableListOf<MdSpan>()
        var cursor = 0
        for (match in inlinePattern.findAll(text)) {
            if (match.range.first > cursor) {
                spans += MdSpan(text.substring(cursor, match.range.first))
            }
            val value = match.value
            spans += when {
                value.startsWith("**") -> MdSpan(value.removeSurrounding("**"), MdStyle.BOLD)
                value.startsWith("~~") -> MdSpan(value.removeSurrounding("~~"), MdStyle.STRIKE)
                value.startsWith("`") -> MdSpan(value.removeSurrounding("`"), MdStyle.CODE)
                else -> MdSpan(value.removeSurrounding("*"), MdStyle.ITALIC)
            }
            cursor = match.range.last + 1
        }
        if (cursor < text.length) spans += MdSpan(text.substring(cursor))
        return spans
    }

    fun isHeading(line: String): Boolean = line.startsWith("# ")

    fun stripLinePrefix(line: String): String = when {
        line.startsWith("# ") -> line.removePrefix("# ")
        line.startsWith("- ") -> "• " + line.removePrefix("- ")
        else -> line
    }
}
