package cz.mendelup.ui.screens.warnings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.mendelup.communication.CommunicationResult
import cz.mendelup.communication.IMendeluRemoteRepository
import cz.mendelup.model.Warning
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WarningsUiState(
    val warnings: List<Warning> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class WarningsViewModel @Inject constructor(
    private val repository: IMendeluRemoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WarningsUiState())
    val uiState: StateFlow<WarningsUiState> = _uiState.asStateFlow()

    init {
        loadWarnings()
    }

    fun loadWarnings() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)

            when (val result = repository.getWarnings()) {
                is CommunicationResult.Success -> {
                    // Filter out archived warnings and sort by date (newest first)
                    val filteredWarnings = result.data.items
                        .filter { !it.archived }
                        .sortedByDescending { it.date ?: it.created }
                    _uiState.value = _uiState.value.copy(
                        warnings = filteredWarnings,
                        loading = false
                    )
                }
                is CommunicationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.error.message,
                        loading = false
                    )
                }
                is CommunicationResult.ConnectionError -> {
                    _uiState.value = _uiState.value.copy(
                        error = "Network error",
                        loading = false
                    )
                }
                is CommunicationResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        error = result.exception.message,
                        loading = false
                    )
                }
            }
        }
    }
}
