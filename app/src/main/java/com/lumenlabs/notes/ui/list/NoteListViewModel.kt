package com.lumenlabs.notes.ui.list

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumenlabs.notes.data.Note
import com.lumenlabs.notes.data.NoteRepository
import com.lumenlabs.notes.ui.widget.NotesWidgetProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ListTab { NOTES, ARCHIVE, TRASH }
enum class NoteSort { UPDATED, CREATED, TITLE }

data class NoteListUiState(
    val tab: ListTab = ListTab.NOTES,
    val query: String = "",
    val sort: NoteSort = NoteSort.UPDATED,
    val notes: List<Note> = emptyList(),
    val pinned: List<Note> = emptyList(),
    val others: List<Note> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class NoteListViewModel(
    private val appContext: Context,
    private val repository: NoteRepository
) : ViewModel() {

    private fun refreshWidget() {
        NotesWidgetProvider.updateAll(appContext)
    }

    private val tab = MutableStateFlow(ListTab.NOTES)
    private val query = MutableStateFlow("")
    private val sort = MutableStateFlow(NoteSort.UPDATED)

    val uiState: StateFlow<NoteListUiState> =
        combine(tab, query, sort) { t, q, s -> Triple(t, q, s) }
            .flatMapLatest { (t, q, _) ->
                val base = when (t) {
                    ListTab.NOTES -> if (q.isBlank()) repository.observeActive() else repository.searchActive(q.trim())
                    ListTab.ARCHIVE -> repository.observeArchived()
                    ListTab.TRASH -> repository.observeTrashed()
                }
                base.map { list -> Triple(t, q, list) }
            }
            .combine(sort) { (t, q, list), s ->
                val sorted = when (s) {
                    NoteSort.UPDATED -> list.sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.updatedAt })
                    NoteSort.CREATED -> list.sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.createdAt })
                    NoteSort.TITLE -> list.sortedWith(compareByDescending<Note> { it.isPinned }.thenBy { it.title.lowercase() })
                }
                NoteListUiState(
                    tab = t,
                    query = q,
                    sort = s,
                    notes = sorted,
                    pinned = sorted.filter { it.isPinned },
                    others = sorted.filterNot { it.isPinned }
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NoteListUiState())

    fun setTab(newTab: ListTab) { tab.value = newTab }
    fun setQuery(value: String) { query.value = value }
    fun setSort(value: NoteSort) { sort.value = value }

    fun createNote(onCreated: (Long) -> Unit) = viewModelScope.launch {
        onCreated(repository.createNote())
        refreshWidget()
    }

    fun togglePin(note: Note) = viewModelScope.launch {
        repository.setPinned(note.id, !note.isPinned)
            refreshWidget()
    }

    fun archive(note: Note) = viewModelScope.launch {
        repository.setArchived(note.id, !note.isArchived)
            refreshWidget()
    }

    fun trash(note: Note) = viewModelScope.launch {
        repository.setTrashed(note.id, true)
            refreshWidget()
    }

    fun restore(note: Note) = viewModelScope.launch {
        repository.setTrashed(note.id, false)
            refreshWidget()
    }

    fun duplicate(note: Note) = viewModelScope.launch {
        repository.duplicate(note)
            refreshWidget()
    }

    fun deleteForever(note: Note) = viewModelScope.launch {
        repository.deleteForever(note.id)
            refreshWidget()
    }
}
