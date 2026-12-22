package com.lumenlabs.notes

import com.lumenlabs.notes.data.Converters
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun emptyListRoundTrips() {
        assertEquals(emptyList<String>(), converters.toTags(converters.fromTags(emptyList())))
    }

    @Test
    fun tagsRoundTrip() {
        val tags = listOf("work", "ideas", "2026")
        assertEquals(tags, converters.toTags(converters.fromTags(tags)))
    }

    @Test
    fun tagsWithSpecialCharactersRoundTrip() {
        val tags = listOf("a\\b", "with space", "#hash")
        assertEquals(tags, converters.toTags(converters.fromTags(tags)))
    }
}
