package cz.mendelup.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.mendelup.communication.CommunicationResult
import cz.mendelup.communication.IMendeluRemoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FacilityListViewModel @Inject constructor(
    private val repository: IMendeluRemoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityListUiState())
    val uiState: StateFlow<FacilityListUiState> = _uiState.asStateFlow()

    init {
        loadFacilities()
    }

    fun loadFacilities() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            
            val result = repository.getFacilities()
            
            when (result) {
                is CommunicationResult.Success -> {
                    _uiState.update { 
                        it.copy(loading = false, facilities = result.data.items) 
                    }
                }
                is CommunicationResult.Error -> {
                    _uiState.update { 
                        it.copy(loading = false, error = result.error) 
                    }
                }
                is CommunicationResult.ConnectionError -> {
                     // Handle connection error appropriately, maybe set a specific error state
                     _uiState.update { it.copy(loading = false) }
                }
                is CommunicationResult.Exception -> {
                     // Handle exception
                     _uiState.update { it.copy(loading = false) }
                }
            }
        }
    }
}
