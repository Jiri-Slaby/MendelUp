package cz.mendelup.ui.screens.editnote

data class EditNoteUiState(
    val noteId: Long = 0,
    val noteText: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)
