package cz.mendelup.ui.screens.menu

import cz.mendelup.model.Facility
import cz.mendelup.model.MenuDay

data class MenuUiState(
    val loading: Boolean = false,
    val facilities: List<Facility> = emptyList(),
    val selectedFacilityId: Int? = null,
    val menuDays: List<MenuDay> = emptyList(),
    val error: String? = null,
    val toastMessage: String? = null,
    val plannedMealKeys: Set<String> = emptySet() // Format: "mealId_dateMillis"
)
