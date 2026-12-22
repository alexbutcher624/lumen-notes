package com.lumenlabs.notes.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromTags(tags: List<String>): String =
        tags.joinToString(separator = "\u0001") { it.replace("\\", "\\\\") }

    @TypeConverter
    fun toTags(raw: String): List<String> =
        if (raw.isEmpty()) {
            emptyList()
        } else {
            raw.split("\u0001").map { it.replace("\\\\", "\\") }
        }
}
