package cz.mendelup

import cz.mendelup.data.IMealPlanRepository
import cz.mendelup.model.database.PlannedMeal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for MealPlan Repository
 * Tests meal planning operations
 */
class MealPlanRepositoryUnitTests {

    private lateinit var repository: FakeMealPlanRepository

    @Before
    fun setup() {
        repository = FakeMealPlanRepository()
    }

    // Priority: HIGH
    @Test
    fun addMealToPlan_addsMealToRepository() = runTest {
        val meal = createTestMeal(mealId = 1)
        val id = repository.addMealToPlan(meal)
        
        assertTrue(id > 0)
        assertNotNull(repository.getPlannedMeal(1, meal.menuDate))
    }

    // Priority: HIGH
    @Test
    fun getPlannedMeal_existingMeal_returnsMeal() = runTest {
        val meal = createTestMeal(mealId = 1)
        repository.addMealToPlan(meal)
        
        val retrieved = repository.getPlannedMeal(1, meal.menuDate)
        
        assertNotNull(retrieved)
        assertEquals("Test Meal", retrieved?.mealName)
    }

    // Priority: HIGH
    @Test
    fun getPlannedMeal_nonExisting_returnsNull() = runTest {
        val meal = repository.getPlannedMeal(999, System.currentTimeMillis())
        assertNull(meal)
    }

    // Priority: HIGH
    @Test
    fun removeMealFromPlan_removesMealFromRepository() = runTest {
        val meal = createTestMeal(mealId = 1)
        repository.addMealToPlan(meal)
        
        repository.removeMealFromPlan(meal)
        
        assertNull(repository.getPlannedMeal(1, meal.menuDate))
    }

    // Priority: MEDIUM
    @Test
    fun removeMealFromPlanById_removesMealById() = runTest {
        val meal = createTestMeal(mealId = 1)
        val id = repository.addMealToPlan(meal)
        
        repository.removeMealFromPlanById(id)
        
        assertTrue(repository.meals.value.isEmpty())
    }

    // Priority: MEDIUM
    @Test
    fun duplicateMealCheck_sameMealAndDate_findsExisting() = runTest {
        val meal = createTestMeal(mealId = 1, menuDate = 1000L)
        repository.addMealToPlan(meal)
        
        // Same meal and date should be found
        assertNotNull(repository.getPlannedMeal(1, 1000L))
    }

    // Priority: MEDIUM
    @Test
    fun duplicateMealCheck_sameMealDifferentDate_notFound() = runTest {
        val meal = createTestMeal(mealId = 1, menuDate = 1000L)
        repository.addMealToPlan(meal)
        
        // Same meal, different date - not found
        assertNull(repository.getPlannedMeal(1, 2000L))
    }

    // Priority: LOW
    @Test
    fun duplicateMealCheck_differentMealSameDate_notFound() = runTest {
        val meal = createTestMeal(mealId = 1, menuDate = 1000L)
        repository.addMealToPlan(meal)
        
        // Different meal, same date - not found
        assertNull(repository.getPlannedMeal(2, 1000L))
    }

    // Priority: LOW
    @Test
    fun addMultipleMeals_allMealsExist() = runTest {
        repository.addMealToPlan(createTestMeal(mealId = 1))
        repository.addMealToPlan(createTestMeal(mealId = 2))
        repository.addMealToPlan(createTestMeal(mealId = 3))
        
        assertEquals(3, repository.meals.value.size)
    }

    private fun createTestMeal(
        mealId: Int,
        menuDate: Long = System.currentTimeMillis()
    ) = PlannedMeal(
        mealId = mealId,
        mealName = "Test Meal",
        mealNameEn = "Test Meal EN",
        categoryName = "Main",
        categoryNameEn = "Main EN",
        priceStudent = 50.0,
        priceExternal = 80.0,
        allergenIds = "1,3,7",
        menuDate = menuDate,
        facilityId = 1,
        facilityName = "Menza",
        facilityNameEn = "Canteen"
    )
}

/**
 * Fake implementation of IMealPlanRepository for unit tests
 */
class FakeMealPlanRepository : IMealPlanRepository {
    val meals = MutableStateFlow<List<PlannedMeal>>(emptyList())
    private var currentId = 1L

    override fun getAllPlannedMeals(): Flow<List<PlannedMeal>> = meals

    override suspend fun getPlannedMeal(mealId: Int, menuDate: Long): PlannedMeal? {
        return meals.value.find { it.mealId == mealId && it.menuDate == menuDate }
    }

    override suspend fun addMealToPlan(meal: PlannedMeal): Long {
        val newMeal = meal.copy(id = currentId++)
        meals.value = meals.value + newMeal
        return newMeal.id
    }

    override suspend fun removeMealFromPlan(meal: PlannedMeal) {
        meals.value = meals.value.filter { it.mealId != meal.mealId || it.menuDate != meal.menuDate }
    }

    override suspend fun removeMealFromPlanById(id: Long) {
        meals.value = meals.value.filter { it.id != id }
    }
}
