package com.lumenlabs.notes.data

import androidx.annotation.ColorInt
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val body: String = "",
    val tags: List<String> = emptyList(),
    @ColorInt val color: Int = NoteColors.DEFAULT,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isTrashed: Boolean = false,
    val reminderAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isBlank: Boolean get() = title.isBlank() && body.isBlank()
    val wordCount: Int get() = body.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
}

object NoteColors {
    const val DEFAULT = 0x00000000.toInt() // theme surface
    val palette = listOf(
        0x00000000.toInt(), // theme
        0xFFF6D8E8.toInt(), // blush
        0xFFFFE9C9.toInt(), // amber
        0xFFDFF3D8.toInt(), // mint
        0xFFD9E8FF.toInt(), // sky
        0xFFE6DEFF.toInt(), // lavender
        0xFFFFD9D2.toInt()  // coral
    )
}
