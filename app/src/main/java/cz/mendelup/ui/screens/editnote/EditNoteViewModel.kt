package cz.mendelup.ui.screens.editnote

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.mendelup.data.INoteRepository
import cz.mendelup.model.database.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class EditNoteViewModel @Inject constructor(
    private val noteRepository: INoteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditNoteUiState())
    val uiState: StateFlow<EditNoteUiState> = _uiState.asStateFlow()

    private val noteId: Long = savedStateHandle.get<Long>("noteId") ?: 0L

    init {
        loadNote()
    }

    private fun loadNote() {
        viewModelScope.launch {
            val note = noteRepository.getNoteById(noteId)
            if (note != null) {
                _uiState.update { 
                    it.copy(
                        noteId = note.id,
                        noteText = note.text,
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onNoteTextChanged(text: String) {
        _uiState.update { it.copy(noteText = text) }
    }

    fun saveNote() {
        val currentText = _uiState.value.noteText.trim()
        if (currentText.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            
            val updatedNote = Note(
                id = noteId,
                text = currentText,
                creationDate = Date() // Aktualizovat datum při editaci
            )
            noteRepository.updateNote(updatedNote)
            
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }
}
