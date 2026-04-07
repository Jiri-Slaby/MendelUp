package cz.mendelup.ui.screens.detail

import cz.mendelup.model.Facility

data class FacilityDetailUiState(
    val loading: Boolean = false,
    val facility: Facility? = null
)
