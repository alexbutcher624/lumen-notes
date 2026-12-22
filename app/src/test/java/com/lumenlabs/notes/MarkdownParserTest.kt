package com.lumenlabs.notes

import com.lumenlabs.notes.ui.components.MdSpan
import com.lumenlabs.notes.ui.components.MdStyle
import com.lumenlabs.notes.ui.components.MarkdownParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownParserTest {

    @Test
    fun plainTextReturnsSingleSpan() {
        assertEquals(listOf(MdSpan("hello world")), MarkdownParser.parseInline("hello world"))
    }

    @Test
    fun boldIsParsed() {
        assertEquals(
            listOf(MdSpan("a "), MdSpan("bold", MdStyle.BOLD), MdSpan(" b")),
            MarkdownParser.parseInline("a **bold** b")
        )
    }

    @Test
    fun italicDoesNotEatBoldMarkers() {
        assertEquals(
            listOf(MdSpan("x", MdStyle.ITALIC), MdSpan(" and ", MdStyle.PLAIN), MdSpan("y", MdStyle.BOLD)),
            MarkdownParser.parseInline("*x* and **y**")
        )
    }

    @Test
    fun strikethroughAndCodeAreParsed() {
        assertEquals(
            listOf(MdSpan("gone", MdStyle.STRIKE), MdSpan(" "), MdSpan("val x = 1", MdStyle.CODE)),
            MarkdownParser.parseInline("~~gone~~ `val x = 1`")
        )
    }

    @Test
    fun linePrefixes() {
        assertTrue(MarkdownParser.isHeading("# Title"))
        assertFalse(MarkdownParser.isHeading("#NoSpace"))
        assertEquals("Title", MarkdownParser.stripLinePrefix("# Title"))
        assertEquals("• item", MarkdownParser.stripLinePrefix("- item"))
        assertEquals("plain", MarkdownParser.stripLinePrefix("plain"))
    }
}
