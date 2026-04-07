package cz.mendelup.ui.screens.addnote

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.mendelup.model.database.MendeluDao
import cz.mendelup.model.database.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddNoteViewModel @Inject constructor(
    private val dao: MendeluDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddNoteUiState())
    val uiState: StateFlow<AddNoteUiState> = _uiState.asStateFlow()

    fun onNoteTextChanged(text: String) {
        _uiState.update { it.copy(noteText = text) }
    }

    fun onImageCaptured(uri: Uri) {
        _uiState.update { it.copy(capturedImageUri = uri, isProcessingImage = true) }
    }

    fun onTextRecognized(text: String) {
        // Replace newlines with spaces to make text appear on one line
        val singleLineText = text.replace("\n", " ").replace("\\s+".toRegex(), " ").trim()
        _uiState.update { 
            it.copy(
                noteText = if (it.noteText.isBlank()) singleLineText else it.noteText + " " + singleLineText,
                isProcessingImage = false
            ) 
        }
    }

    fun onTextRecognitionFailed() {
        _uiState.update { it.copy(isProcessingImage = false) }
    }
    
    fun showImageSourceDialog() {
        _uiState.update { it.copy(showImageSourceDialog = true) }
    }
    
    fun hideImageSourceDialog() {
        _uiState.update { it.copy(showImageSourceDialog = false) }
    }

    fun saveNote() {
        val text = _uiState.value.noteText.trim()
        if (text.isBlank()) return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            dao.insertNote(Note(text = text))
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }
}
