package cz.mendelup

import cz.mendelup.data.INoteRepository
import cz.mendelup.model.database.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.Date

/**
 * Unit tests for Note Repository
 * Tests note CRUD operations
 */
class NoteRepositoryUnitTests {

    private lateinit var repository: FakeNoteRepository

    @Before
    fun setup() {
        repository = FakeNoteRepository()
    }

    // Priority: HIGH
    @Test
    fun insertNote_addsNoteToRepository() = runTest {
        val note = Note(text = "Test note")
        val id = repository.insertNote(note)
        
        assertTrue(id > 0)
        assertNotNull(repository.getNoteById(id))
    }

    // Priority: HIGH
    @Test
    fun getNoteById_existingNote_returnsNote() = runTest {
        val note = Note(text = "Test note content")
        val id = repository.insertNote(note)
        
        val retrievedNote = repository.getNoteById(id)
        
        assertNotNull(retrievedNote)
        assertEquals("Test note content", retrievedNote?.text)
    }

    // Priority: HIGH
    @Test
    fun getNoteById_nonExistingNote_returnsNull() = runTest {
        val note = repository.getNoteById(999)
        assertNull(note)
    }

    // Priority: HIGH
    @Test
    fun deleteNote_removesNoteFromRepository() = runTest {
        val note = Note(id = 1, text = "To be deleted")
        repository.insertNote(note)
        
        assertNotNull(repository.getNoteById(1))
        repository.deleteNote(note)
        assertNull(repository.getNoteById(1))
    }

    // Priority: MEDIUM
    @Test
    fun updateNote_modifiesExistingNote() = runTest {
        val note = Note(id = 1, text = "Original text")
        repository.insertNote(note)
        
        val updatedNote = note.copy(text = "Updated text")
        repository.updateNote(updatedNote)
        
        val retrievedNote = repository.getNoteById(1)
        assertEquals("Updated text", retrievedNote?.text)
    }

    // Priority: MEDIUM
    @Test
    fun deleteNoteById_removesNoteById() = runTest {
        val note = Note(text = "Test")
        val id = repository.insertNote(note)
        
        assertNotNull(repository.getNoteById(id))
        repository.deleteNoteById(id)
        assertNull(repository.getNoteById(id))
    }

    // Priority: LOW
    @Test
    fun insertMultipleNotes_allNotesExist() = runTest {
        repository.insertNote(Note(text = "Note 1"))
        repository.insertNote(Note(text = "Note 2"))
        repository.insertNote(Note(text = "Note 3"))
        
        assertEquals(3, repository.notes.value.size)
    }
}

/**
 * Fake implementation of INoteRepository for unit tests
 */
class FakeNoteRepository : INoteRepository {
    val notes = MutableStateFlow<List<Note>>(emptyList())
    private var currentId = 1L

    override fun getAllNotes(): Flow<List<Note>> = notes

    override suspend fun getNoteById(id: Long): Note? {
        return notes.value.find { it.id == id }
    }

    override suspend fun insertNote(note: Note): Long {
        val newNote = note.copy(id = currentId++)
        notes.value = notes.value + newNote
        return newNote.id
    }

    override suspend fun updateNote(note: Note) {
        notes.value = notes.value.map { if (it.id == note.id) note else it }
    }

    override suspend fun deleteNote(note: Note) {
        notes.value = notes.value.filter { it.id != note.id }
    }

    override suspend fun deleteNoteById(id: Long) {
        notes.value = notes.value.filter { it.id != id }
    }
}
