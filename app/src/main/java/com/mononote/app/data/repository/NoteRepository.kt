package com.mononote.app.data.repository

import com.mononote.app.data.local.dao.NoteDao
import com.mononote.app.data.model.NoteItem
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {

    val allNotes: Flow<List<NoteItem>> = noteDao.getAllNotes()

    fun searchNotes(query: String): Flow<List<NoteItem>> {
        return if (query.isBlank()) {
            noteDao.getAllNotes()
        } else {
            noteDao.searchNotes(query.trim())
        }
    }

    suspend fun getNoteById(id: Long): NoteItem? {
        return noteDao.getNoteById(id)
    }

    suspend fun insertNote(
        title: String,
        content: String,
        isPinned: Boolean = false,
        tags: List<String> = emptyList()
    ): Long {
        val note = NoteItem(
            title = title.trim(),
            content = content.trim(),
            isPinned = isPinned,
            tags = tags
        )
        return noteDao.insertNote(note)
    }

    suspend fun updateNote(note: NoteItem) {
        noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(note: NoteItem) {
        noteDao.deleteNote(note)
    }

    suspend fun deleteNoteById(id: Long) {
        noteDao.deleteNoteById(id)
    }
}
