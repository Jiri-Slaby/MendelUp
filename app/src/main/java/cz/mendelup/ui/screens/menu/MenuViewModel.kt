package cz.mendelup.ui.screens.menu

import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.mendelup.communication.CommunicationResult
import cz.mendelup.communication.IMendeluRemoteRepository
import cz.mendelup.data.IMealPlanRepository
import cz.mendelup.model.MenuItem
import cz.mendelup.model.database.PlannedMeal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val repository: IMendeluRemoteRepository,
    private val mealPlanRepository: IMealPlanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        loadFacilities()
        observePlannedMeals()
    }

    private fun observePlannedMeals() {
        viewModelScope.launch {
            mealPlanRepository.getAllPlannedMeals().collect { meals ->
                val keys = meals.map { "${it.mealId}_${it.menuDate}" }.toSet()
                _uiState.update { it.copy(plannedMealKeys = keys) }
            }
        }
    }

    fun isMealPlanned(mealId: Int, menuDate: Long): Boolean {
        val dateMillis = if (menuDate < 100_000_000_000L) menuDate * 1000 else menuDate
        return _uiState.value.plannedMealKeys.contains("${mealId}_${dateMillis}")
    }

    private fun loadFacilities() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true) }
            val result = repository.getFacilities()
            if (result is CommunicationResult.Success) {
                val facilities = result.data.items
                _uiState.update {
                    it.copy(
                        loading = false,
                        facilities = facilities,
                        selectedFacilityId = facilities.firstOrNull()?.id
                    )
                }
                // Load menu for the first facility if available
                facilities.firstOrNull()?.let { loadMenu(it.id) }
            } else {
                _uiState.update { it.copy(loading = false, error = "Failed to load facilities") }
            }
        }
    }

    fun onFacilitySelected(facilityId: Int) {
        _uiState.update { it.copy(selectedFacilityId = facilityId) }
        loadMenu(facilityId)
    }

    private fun loadMenu(facilityId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null, menuDays = emptyList()) }
            val result = repository.getMenu(facilityId)
            if (result is CommunicationResult.Success) {
                val today = System.currentTimeMillis()
                val menuDays = result.data.content.currentWeek.menuDays
                
                // Filter menu days from today until end of week (only days with menu items)
                val filteredDays = menuDays.filter { menuDay ->
                    val dayMillis = if (menuDay.date < 100_000_000_000L) menuDay.date * 1000 else menuDay.date
                    dayMillis >= getStartOfDay(today) && menuDay.menuItems.isNotEmpty()
                }

                _uiState.update { it.copy(loading = false, menuDays = filteredDays) }
            } else {
                _uiState.update { it.copy(loading = false, error = "Failed to load menu") }
            }
        }
    }

    private fun getStartOfDay(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun isSameDay(apiDate: Long, systemDate: Long): Boolean {
        // Convert seconds to milliseconds if necessary
        // Current timestamp in ms is around 1.7e12. 
        // If date is small (e.g. < 1e11), it's likely seconds.
        val date1Millis = if (apiDate < 100_000_000_000L) apiDate * 1000 else apiDate
        
        val cal1 = Calendar.getInstance().apply { timeInMillis = date1Millis }
        val cal2 = Calendar.getInstance().apply { timeInMillis = systemDate }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
    
    fun addMealToPlan(menuItem: MenuItem, menuDate: Long) {
        viewModelScope.launch {
            val facilityId = _uiState.value.selectedFacilityId ?: return@launch
            val facility = _uiState.value.facilities.find { it.id == facilityId }
            val facilityName = facility?.name ?: ""
            val facilityNameEn = facility?.nameEn
            
            // Normalize date to milliseconds
            val dateMillis = if (menuDate < 100_000_000_000L) menuDate * 1000 else menuDate
            
            // Check if already added
            val existing = mealPlanRepository.getPlannedMeal(menuItem.meal.id, dateMillis)
            if (existing != null) {
                _uiState.update { it.copy(toastMessage = "Already in plan") }
                return@launch
            }
            
            val plannedMeal = PlannedMeal(
                mealId = menuItem.meal.id,
                mealName = menuItem.meal.localizedAttributes?.cz?.name 
                    ?: menuItem.meal.localizedAttributes?.en?.name ?: "",
                mealNameEn = menuItem.meal.localizedAttributes?.en?.name,
                categoryName = menuItem.meal.category?.localizedAttributes?.cz?.name,
                categoryNameEn = menuItem.meal.category?.localizedAttributes?.en?.name,
                priceStudent = menuItem.price?.student,
                priceExternal = menuItem.price?.external,
                allergenIds = menuItem.meal.allergenIds?.joinToString(","),
                menuDate = dateMillis,
                facilityId = facilityId,
                facilityName = facilityName,
                facilityNameEn = facilityNameEn
            )
            
            mealPlanRepository.addMealToPlan(plannedMeal)
            _uiState.update { it.copy(toastMessage = "Added to plan") }
        }
    }

    fun removeMealFromPlan(mealId: Int, menuDate: Long) {
        viewModelScope.launch {
            val dateMillis = if (menuDate < 100_000_000_000L) menuDate * 1000 else menuDate
            val existing = mealPlanRepository.getPlannedMeal(mealId, dateMillis)
            if (existing != null) {
                mealPlanRepository.removeMealFromPlan(existing)
                _uiState.update { it.copy(toastMessage = "Removed from plan") }
            }
        }
    }
    
    fun clearToastMessage() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
