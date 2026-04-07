package cz.mendelup

import cz.mendelup.model.database.Note
import cz.mendelup.model.database.PlannedMeal
import org.junit.Test
import org.junit.Assert.*
import java.util.Date

/**
 * Unit tests for data models
 * Tests model creation and default values
 */
class ModelUnitTests {
    
    // Priority: HIGH
    @Test
    fun note_creation_hasDefaultId() {
        val note = Note(text = "Test note")
        assertEquals(0L, note.id)
    }

    // Priority: HIGH
    @Test
    fun note_creation_hasCurrentDate() {
        val beforeCreation = Date()
        val note = Note(text = "Test note")
        val afterCreation = Date()
        
        assertTrue(note.creationDate.time >= beforeCreation.time)
        assertTrue(note.creationDate.time <= afterCreation.time)
    }

    // Priority: MEDIUM
    @Test
    fun note_copy_preservesText() {
        val note = Note(id = 1, text = "Original")
        val copied = note.copy(id = 2)
        
        assertEquals("Original", copied.text)
        assertEquals(2L, copied.id)
    }

    // Priority: HIGH
    @Test
    fun plannedMeal_creation_hasDefaultId() {
        val meal = PlannedMeal(
            mealId = 1,
            mealName = "Test",
            menuDate = System.currentTimeMillis(),
            facilityId = 1,
            facilityName = "Menza"
        )
        assertEquals(0L, meal.id)
    }

    // Priority: MEDIUM
    @Test
    fun plannedMeal_allergenIds_canBeParsed() {
        val meal = PlannedMeal(
            mealId = 1,
            mealName = "Test",
            allergenIds = "1,3,7,12",
            menuDate = System.currentTimeMillis(),
            facilityId = 1,
            facilityName = "Menza"
        )
        
        val allergens = meal.allergenIds?.split(",")?.map { it.trim().toInt() }
        assertEquals(listOf(1, 3, 7, 12), allergens)
    }

    // Priority: LOW
    @Test
    fun plannedMeal_optionalFields_canBeNull() {
        val meal = PlannedMeal(
            mealId = 1,
            mealName = "Test",
            menuDate = System.currentTimeMillis(),
            facilityId = 1,
            facilityName = "Menza"
        )
        
        assertNull(meal.mealNameEn)
        assertNull(meal.categoryName)
        assertNull(meal.priceStudent)
        assertNull(meal.allergenIds)
    }
}
