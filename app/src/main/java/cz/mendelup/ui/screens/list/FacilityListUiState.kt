package cz.mendelup.ui.screens.list

import cz.mendelup.communication.CommunicationError
import cz.mendelup.model.Facility

data class FacilityListUiState(
    val loading: Boolean = false,
    val facilities: List<Facility>? = null,
    val error: CommunicationError? = null
)
