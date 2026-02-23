package com.example.myapp.presentation.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.MyApp
import com.example.myapp.data.model.Note
import com.example.myapp.data.repository.NoteRepository
import com.example.myapp.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Notlar ekranının UI state'i.
 */
data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false
)

/**
 * Notlar ekranının ViewModel'i.
 * Room veritabanı ile entegre çalışır.
 */
class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MyApp
    private val repository: NoteRepository = app.noteRepository
    private val userProfileRepository: UserProfileRepository = app.userProfileRepository

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    /**
     * Veritabanından tüm notları yükler ve gözlemler.
     */
    private fun loadNotes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.getAllNotes().collectLatest { notes ->
                _uiState.value = _uiState.value.copy(
                    notes = notes,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Input text'i günceller.
     */
    fun onInputChange(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }

    /**
     * Yeni not ekler ve input'u temizler.
     */
    fun addNote() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.insertNote(Note(content = text))
            _uiState.value = _uiState.value.copy(inputText = "")
        }
    }

    /**
     * Notu siler (XP kazanmadan).
     */
    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    /**
     * Notu tamamlar: +1 XP kazandırır ve notu siler.
     */
    fun completeNote(note: Note) {
        viewModelScope.launch {
            userProfileRepository.addXp(1)
            repository.deleteNote(note)
        }
    }
}
