package com.example.mynotes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mynotes.data.Note
import com.example.mynotes.data.NoteDatabase
import com.example.mynotes.data.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NoteDatabase.getInstance(application)
    private val repo = NoteRepository(db.noteDao())

    val notes: StateFlow<List<Note>> =
        repo.notes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val n = Note(title = title.trim(), content = content.trim(), lastUpdated = System.currentTimeMillis())
            repo.add(n)
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            repo.update(note.copy(lastUpdated = System.currentTimeMillis()))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repo.delete(note)
        }
    }

    fun toggleStar(note: Note) {
        viewModelScope.launch {
            repo.update(note.copy(isStarred = !note.isStarred, lastUpdated = System.currentTimeMillis()))
        }
    }
}
