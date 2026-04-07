package cz.mendelup.ui.screens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.mendelup.communication.CommunicationResult
import cz.mendelup.communication.IMendeluRemoteRepository
import cz.mendelup.navigation.FacilityDetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FacilityDetailViewModel @Inject constructor(
    private val repository: IMendeluRemoteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityDetailUiState())
    val uiState: StateFlow<FacilityDetailUiState> = _uiState.asStateFlow()

    private val destination = savedStateHandle.toRoute<FacilityDetailDestination>()

    init {
        loadFacility(destination.facilityId)
    }

    private fun loadFacility(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true) }
            val result = repository.getFacilities()
            if (result is CommunicationResult.Success) {
                val facility = result.data.items.find { it.id == id }
                _uiState.update { it.copy(loading = false, facility = facility) }
            } else {
                _uiState.update { it.copy(loading = false) }
            }
        }
    }
}
