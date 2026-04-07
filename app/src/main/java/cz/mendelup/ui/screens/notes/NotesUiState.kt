package cz.mendelup.ui.screens.notes

import cz.mendelup.model.database.Note

data class NotesUiState(
    val notes: List<Note> = emptyList()
)
