package cz.mendelup.fake

import cz.mendelup.data.INoteRepository
import cz.mendelup.model.database.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

/**
 * Fake implementation of INoteRepository for UI tests
 * Provides predictable behavior without actual Room database
 */
class FakeNoteRepositoryImpl @Inject constructor() : INoteRepository {
    
    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    private var currentId = 1L
    
    override fun getAllNotes(): Flow<List<Note>> = _notes
    
    override suspend fun getNoteById(id: Long): Note? {
        return _notes.value.find { it.id == id }
    }
    
    override suspend fun insertNote(note: Note): Long {
        val newNote = note.copy(id = currentId++)
        _notes.value = _notes.value + newNote
        return newNote.id
    }
    
    override suspend fun updateNote(note: Note) {
        _notes.value = _notes.value.map { if (it.id == note.id) note else it }
    }
    
    override suspend fun deleteNote(note: Note) {
        _notes.value = _notes.value.filter { it.id != note.id }
    }
    
    override suspend fun deleteNoteById(id: Long) {
        _notes.value = _notes.value.filter { it.id != id }
    }
    
    // Test helpers
    fun reset() {
        _notes.value = emptyList()
        currentId = 1L
    }
    
    fun addTestNotes(notes: List<Note>) {
        notes.forEach { note ->
            val newNote = note.copy(id = currentId++)
            _notes.value = _notes.value + newNote
        }
    }
}
