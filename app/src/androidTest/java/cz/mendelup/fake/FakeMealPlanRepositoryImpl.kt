package cz.mendelup.fake

import cz.mendelup.data.IMealPlanRepository
import cz.mendelup.model.database.PlannedMeal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

/**
 * Fake implementation of IMealPlanRepository for UI tests
 * Provides predictable behavior without actual Room database
 */
class FakeMealPlanRepositoryImpl @Inject constructor() : IMealPlanRepository {
    
    private val _meals = MutableStateFlow<List<PlannedMeal>>(emptyList())
    private var currentId = 1L
    
    override fun getAllPlannedMeals(): Flow<List<PlannedMeal>> = _meals
    
    override suspend fun getPlannedMeal(mealId: Int, menuDate: Long): PlannedMeal? {
        return _meals.value.find { it.mealId == mealId && it.menuDate == menuDate }
    }
    
    override suspend fun addMealToPlan(meal: PlannedMeal): Long {
        val newMeal = meal.copy(id = currentId++)
        _meals.value = _meals.value + newMeal
        return newMeal.id
    }
    
    override suspend fun removeMealFromPlan(meal: PlannedMeal) {
        _meals.value = _meals.value.filter { it.mealId != meal.mealId || it.menuDate != meal.menuDate }
    }
    
    override suspend fun removeMealFromPlanById(id: Long) {
        _meals.value = _meals.value.filter { it.id != id }
    }
    
    // Test helpers
    fun reset() {
        _meals.value = emptyList()
        currentId = 1L
    }
    
    fun addTestMeals(meals: List<PlannedMeal>) {
        meals.forEach { meal ->
            val newMeal = meal.copy(id = currentId++)
            _meals.value = _meals.value + newMeal
        }
    }
}
