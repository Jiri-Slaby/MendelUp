package cz.mendelup.ui.screens.mealplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.mendelup.data.IMealPlanRepository
import cz.mendelup.model.database.PlannedMeal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MealPlanViewModel @Inject constructor(
    private val mealPlanRepository: IMealPlanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealPlanUiState())
    val uiState: StateFlow<MealPlanUiState> = _uiState.asStateFlow()

    init {
        loadPlannedMeals()
    }

    private fun loadPlannedMeals() {
        viewModelScope.launch {
            mealPlanRepository.getAllPlannedMeals().collect { meals ->
                _uiState.update { 
                    it.copy(
                        plannedMeals = meals,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun removeMeal(meal: PlannedMeal) {
        viewModelScope.launch {
            mealPlanRepository.removeMealFromPlan(meal)
        }
    }
}
