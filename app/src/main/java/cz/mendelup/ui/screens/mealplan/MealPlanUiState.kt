package cz.mendelup.ui.screens.mealplan

import cz.mendelup.model.database.PlannedMeal

data class MealPlanUiState(
    val plannedMeals: List<PlannedMeal> = emptyList(),
    val isLoading: Boolean = true
)
