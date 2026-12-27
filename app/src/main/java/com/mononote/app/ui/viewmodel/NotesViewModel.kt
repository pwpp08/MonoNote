package com.mononote.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mononote.app.data.local.MonoNoteDatabase
import com.mononote.app.data.model.NoteItem
import com.mononote.app.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val db = MonoNoteDatabase.getDatabase(application.applicationContext)
    private val noteRepository = NoteRepository(db.noteDao())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val notes: StateFlow<List<NoteItem>> = _searchQuery
        .flatMapLatest { query -> noteRepository.searchNotes(query) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun saveNote(id: Long, title: String, content: String, isPinned: Boolean, tags: List<String>) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            if (id == 0L) {
                noteRepository.insertNote(title, content, isPinned, tags)
            } else {
                val existing = noteRepository.getNoteById(id)
                if (existing != null) {
                    noteRepository.updateNote(
                        existing.copy(
                            title = title.trim(),
                            content = content.trim(),
                            isPinned = isPinned,
                            tags = tags
                        )
                    )
                }
            }
        }
    }

    fun togglePin(note: NoteItem) {
        viewModelScope.launch {
            noteRepository.updateNote(note.copy(isPinned = !note.isPinned))
        }
    }

    fun deleteNote(note: NoteItem) {
        viewModelScope.launch {
            noteRepository.deleteNote(note)
        }
    }
}
