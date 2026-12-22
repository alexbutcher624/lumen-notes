package com.lumenlabs.notes.ui.editor

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumenlabs.notes.data.ChecklistItem
import com.lumenlabs.notes.data.Note
import com.lumenlabs.notes.data.NoteRepository
import com.lumenlabs.notes.data.ReminderScheduler
import com.lumenlabs.notes.ui.widget.NotesWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EditorUiState(
    val note: Note? = null,
    val checklist: List<ChecklistItem> = emptyList(),
    val isPreview: Boolean = false
) {
    val checklistDone: Int get() = checklist.count { it.isChecked }
}

class NoteEditorViewModel(
    private val appContext: Context,
    private val repository: NoteRepository,
    private val noteId: Long
) : ViewModel() {

    private val preview = MutableStateFlow(false)

    val uiState: StateFlow<EditorUiState> = combine(
        repository.observeNote(noteId),
        repository.observeChecklist(noteId),
        preview
    ) { note, checklist, isPreview ->
        EditorUiState(note = note, checklist = checklist, isPreview = isPreview)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EditorUiState())

    fun updateTitle(title: String) = updateNote { it.copy(title = title) }
    fun updateBody(body: String) = updateNote { it.copy(body = body) }
    fun updateTags(tags: List<String>) = updateNote { it.copy(tags = tags.distinct()) }
    fun updateColor(color: Int) = updateNote { it.copy(color = color) }

    fun togglePin() = updateNote { it.copy(isPinned = !it.isPinned) }
    fun toggleArchive() = updateNote { it.copy(isArchived = !it.isArchived) }
    fun moveToTrash() = viewModelScope.launch { repository.setTrashed(noteId, true) }
    fun restore() = viewModelScope.launch { repository.setTrashed(noteId, false) }
    fun deleteForever() = viewModelScope.launch { repository.deleteForever(noteId) }

    fun togglePreview() { preview.value = !preview.value }

    fun setReminder(triggerAt: Long?) = viewModelScope.launch {
        uiState.value.note?.let { note ->
            repository.save(note.copy(reminderAt = triggerAt))
            if (triggerAt == null) {
                ReminderScheduler.cancel(appContext, note.id)
            } else {
                ReminderScheduler.schedule(appContext, note.id, note.title, triggerAt)
            }
        }
    }

    fun addChecklistItem(text: String) = viewModelScope.launch {
        val size = uiState.value.checklist.size
        repository.addChecklistItem(noteId, text, size)
    }

    fun toggleChecklistItem(item: ChecklistItem) = viewModelScope.launch {
        repository.updateChecklistItem(item.copy(isChecked = !item.isChecked))
    }

    fun removeChecklistItem(item: ChecklistItem) = viewModelScope.launch {
        repository.deleteChecklistItem(item)
    }

    fun updateChecklistText(item: ChecklistItem, text: String) = viewModelScope.launch {
        repository.updateChecklistItem(item.copy(text = text))
    }

    fun moveChecklistItem(item: ChecklistItem, delta: Int) = viewModelScope.launch {
        val list = uiState.value.checklist.toMutableList()
        val index = list.indexOfFirst { it.id == item.id }
        val target = index + delta
        if (index < 0 || target !in list.indices) return@launch
        val first = list[index].copy(position = target)
        val second = list[target].copy(position = index)
        list[index] = second
        list[target] = first
        repository.updateChecklistItem(first)
        repository.updateChecklistItem(second)
    }

    private fun updateNote(transform: (Note) -> Note) = viewModelScope.launch {
        uiState.value.note?.let {
            repository.save(transform(it))
            NotesWidgetProvider.updateAll(appContext)
        }
    }
}
