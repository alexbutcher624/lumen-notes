package com.lumenlabs.notes.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query(
        "SELECT * FROM notes WHERE isTrashed = 0 AND isArchived = 0 " +
            "ORDER BY isPinned DESC, updatedAt DESC"
    )
    fun observeActive(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isArchived = 1 AND isTrashed = 0 ORDER BY updatedAt DESC")
    fun observeArchived(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE isTrashed = 1 ORDER BY updatedAt DESC")
    fun observeTrashed(): Flow<List<Note>>

    @Query(
        "SELECT * FROM notes WHERE isTrashed = 0 AND isArchived = 0 AND " +
            "(title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%') " +
            "ORDER BY isPinned DESC, updatedAt DESC"
    )
    fun searchActive(query: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    fun observeNote(id: Long): Flow<Note?>

    @Query("SELECT * FROM notes WHERE isTrashed = 0 ORDER BY updatedAt DESC")
    fun getAllSync(): List<Note>

    @Query("SELECT * FROM notes WHERE isTrashed = 0 AND isArchived = 0 ORDER BY updatedAt DESC LIMIT 5")
    fun getRecentSync(): List<Note>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: Note): Long

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE notes SET isPinned = :pinned, updatedAt = :now WHERE id = :id")
    suspend fun setPinned(id: Long, pinned: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isArchived = :archived, updatedAt = :now WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET isTrashed = :trashed, updatedAt = :now WHERE id = :id")
    suspend fun setTrashed(id: Long, trashed: Boolean, now: Long = System.currentTimeMillis())

    @Query("SELECT * FROM checklist_items WHERE noteId = :noteId ORDER BY position ASC, id ASC")
    fun observeChecklist(noteId: Long): Flow<List<ChecklistItem>>

    @Query("SELECT * FROM checklist_items WHERE noteId = :noteId ORDER BY position ASC, id ASC")
    suspend fun getChecklist(noteId: Long): List<ChecklistItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklistItem(item: ChecklistItem): Long

    @Update
    suspend fun updateChecklistItem(item: ChecklistItem)

    @Delete
    suspend fun deleteChecklistItem(item: ChecklistItem)

    @Query("DELETE FROM checklist_items WHERE noteId = :noteId")
    suspend fun deleteChecklistFor(noteId: Long)
}
