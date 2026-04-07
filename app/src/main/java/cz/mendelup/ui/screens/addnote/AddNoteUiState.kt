package cz.mendelup.ui.screens.addnote

import android.net.Uri

data class AddNoteUiState(
    val noteText: String = "",
    val capturedImageUri: Uri? = null,
    val isProcessingImage: Boolean = false,
    val showImageSourceDialog: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)
