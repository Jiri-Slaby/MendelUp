package cz.mendelup.data

import cz.mendelup.model.database.MendeluDao
import cz.mendelup.model.database.Note
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface INoteRepository {
    fun getAllNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Note?
    suspend fun insertNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun deleteNoteById(id: Long)
}

class NoteRepositoryImpl @Inject constructor(
    private val dao: MendeluDao
) : INoteRepository {
    
    override fun getAllNotes(): Flow<List<Note>> {
        return dao.getAllNotes()
    }
    
    override suspend fun getNoteById(id: Long): Note? {
        return dao.getNoteById(id)
    }
    
    override suspend fun insertNote(note: Note): Long {
        return dao.insertNote(note)
    }
    
    override suspend fun updateNote(note: Note) {
        dao.updateNote(note)
    }
    
    override suspend fun deleteNote(note: Note) {
        dao.deleteNote(note)
    }
    
    override suspend fun deleteNoteById(id: Long) {
        dao.deleteNoteById(id)
    }
}
