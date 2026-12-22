package com.lumenlabs.notes.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val dao: NoteDao) {

    fun observeActive(): Flow<List<Note>> = dao.observeActive()
    fun observeArchived(): Flow<List<Note>> = dao.observeArchived()
    fun observeTrashed(): Flow<List<Note>> = dao.observeTrashed()
    fun searchActive(query: String): Flow<List<Note>> = dao.searchActive(query)
    fun observeNote(id: Long): Flow<Note?> = dao.observeNote(id)
    fun observeChecklist(noteId: Long): Flow<List<ChecklistItem>> = dao.observeChecklist(noteId)

    suspend fun createNote(): Long {
        val now = System.currentTimeMillis()
        return dao.insert(Note(createdAt = now, updatedAt = now))
    }

    suspend fun duplicate(note: Note): Long {
        val now = System.currentTimeMillis()
        val copy = note.copy(
            id = 0,
            isPinned = false,
            isArchived = false,
            isTrashed = false,
            reminderAt = null,
            createdAt = now,
            updatedAt = now
        )
        val newId = dao.insert(copy)
        dao.getChecklist(note.id).forEach { item ->
            dao.insertChecklistItem(item.copy(id = 0, noteId = newId))
        }
        return newId
    }

    suspend fun save(note: Note) {
        val stamped = note.copy(updatedAt = System.currentTimeMillis())
        if (stamped.id == 0L) dao.insert(stamped) else dao.update(stamped)
    }

    suspend fun deleteForever(id: Long) {
        dao.deleteChecklistFor(id)
        dao.deleteById(id)
    }

    suspend fun setPinned(id: Long, pinned: Boolean) = dao.setPinned(id, pinned)
    suspend fun setArchived(id: Long, archived: Boolean) = dao.setArchived(id, archived)
    suspend fun setTrashed(id: Long, trashed: Boolean) = dao.setTrashed(id, trashed)

    suspend fun addChecklistItem(noteId: Long, text: String, position: Int): Long =
        dao.insertChecklistItem(
            ChecklistItem(noteId = noteId, text = text, position = position)
        )

    suspend fun updateChecklistItem(item: ChecklistItem) = dao.updateChecklistItem(item)
    suspend fun deleteChecklistItem(item: ChecklistItem) = dao.deleteChecklistItem(item)
}
