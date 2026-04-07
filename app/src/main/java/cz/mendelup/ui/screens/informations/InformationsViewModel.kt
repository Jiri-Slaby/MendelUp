package cz.mendelup.ui.screens.informations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.mendelup.communication.CommunicationResult
import cz.mendelup.communication.IMendeluRemoteRepository
import cz.mendelup.model.News
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InformationsUiState(
    val news: List<News> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class InformationsViewModel @Inject constructor(
    private val repository: IMendeluRemoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InformationsUiState())
    val uiState: StateFlow<InformationsUiState> = _uiState.asStateFlow()

    init {
        loadNews()
    }

    fun loadNews() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)

            when (val result = repository.getNews()) {
                is CommunicationResult.Success -> {
                    // Filter out archived news and sort by created date (newest first)
                    val filteredNews = result.data.items
                        .filter { !it.isArchived }
                        .sortedByDescending { it.created }
                    _uiState.value = _uiState.value.copy(
                        news = filteredNews,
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
