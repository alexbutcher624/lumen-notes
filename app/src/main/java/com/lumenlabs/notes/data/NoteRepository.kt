package com.lumenlabs.notes.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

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

    suspend fun exportNotes(): String {
        val array = JSONArray()
        dao.getAllSync().forEach { note ->
            val obj = JSONObject()
                .put("title", note.title)
                .put("body", note.body)
                .put("tags", JSONArray(note.tags))
                .put("color", note.color)
                .put("isPinned", note.isPinned)
                .put("isArchived", note.isArchived)
                .put("reminderAt", note.reminderAt ?: JSONObject.NULL)
                .put("createdAt", note.createdAt)
                .put("updatedAt", note.updatedAt)
            val checklist = JSONArray()
            dao.getChecklist(note.id).forEach { item ->
                checklist.put(
                    JSONObject()
                        .put("text", item.text)
                        .put("isChecked", item.isChecked)
                        .put("position", item.position)
                )
            }
            obj.put("checklist", checklist)
            array.put(obj)
        }
        return array.toString(2)
    }

    suspend fun importNotes(json: String): Int {
        val array = JSONArray(json)
        var imported = 0
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val now = System.currentTimeMillis()
            val note = Note(
                title = obj.optString("title"),
                body = obj.optString("body"),
                tags = List(obj.optJSONArray("tags")?.length() ?: 0) { idx ->
                    obj.getJSONArray("tags").getString(idx)
                },
                color = obj.optInt("color"),
                isPinned = obj.optBoolean("isPinned"),
                isArchived = obj.optBoolean("isArchived"),
                reminderAt = if (obj.isNull("reminderAt")) null else obj.optLong("reminderAt"),
                createdAt = obj.optLong("createdAt", now),
                updatedAt = obj.optLong("updatedAt", now)
            )
            val newId = dao.insert(note)
            val checklist = obj.optJSONArray("checklist")
            if (checklist != null) {
                for (j in 0 until checklist.length()) {
                    val item = checklist.getJSONObject(j)
                    dao.insertChecklistItem(
                        ChecklistItem(
                            noteId = newId,
                            text = item.optString("text"),
                            isChecked = item.optBoolean("isChecked"),
                            position = item.optInt("position", j)
                        )
                    )
                }
            }
            imported++
        }
        return imported
    }

    suspend fun addChecklistItem(noteId: Long, text: String, position: Int): Long =
        dao.insertChecklistItem(
            ChecklistItem(noteId = noteId, text = text, position = position)
        )

    suspend fun updateChecklistItem(item: ChecklistItem) = dao.updateChecklistItem(item)
    suspend fun deleteChecklistItem(item: ChecklistItem) = dao.deleteChecklistItem(item)
}
