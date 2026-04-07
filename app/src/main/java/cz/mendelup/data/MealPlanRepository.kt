package cz.mendelup.data

import cz.mendelup.model.database.MendeluDao
import cz.mendelup.model.database.PlannedMeal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface IMealPlanRepository {
    fun getAllPlannedMeals(): Flow<List<PlannedMeal>>
    suspend fun getPlannedMeal(mealId: Int, menuDate: Long): PlannedMeal?
    suspend fun addMealToPlan(meal: PlannedMeal): Long
    suspend fun removeMealFromPlan(meal: PlannedMeal)
    suspend fun removeMealFromPlanById(id: Long)
}

class MealPlanRepositoryImpl @Inject constructor(
    private val dao: MendeluDao
) : IMealPlanRepository {
    
    override fun getAllPlannedMeals(): Flow<List<PlannedMeal>> {
        return dao.getAllPlannedMeals()
    }
    
    override suspend fun getPlannedMeal(mealId: Int, menuDate: Long): PlannedMeal? {
        return dao.getPlannedMeal(mealId, menuDate)
    }
    
    override suspend fun addMealToPlan(meal: PlannedMeal): Long {
        return dao.insertPlannedMeal(meal)
    }
    
    override suspend fun removeMealFromPlan(meal: PlannedMeal) {
        dao.deletePlannedMeal(meal)
    }
    
    override suspend fun removeMealFromPlanById(id: Long) {
        dao.deletePlannedMealById(id)
    }
}
