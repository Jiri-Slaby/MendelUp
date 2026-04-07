package cz.mendelup.ui.activities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.mendelup.datastore.IDataStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class StartDestinationState {
    object Loading : StartDestinationState()
    data class Ready(val isWelcomeShown: Boolean) : StartDestinationState()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val dataStoreRepository: IDataStoreRepository
) : ViewModel() {

    private val _startDestinationState = MutableStateFlow<StartDestinationState>(StartDestinationState.Loading)
    val startDestinationState: StateFlow<StartDestinationState> = _startDestinationState.asStateFlow()

    init {
        checkWelcomeState()
    }

    private fun checkWelcomeState() {
        viewModelScope.launch {
            val isWelcomeShown = dataStoreRepository.isWelcomeShown()
            _startDestinationState.value = StartDestinationState.Ready(isWelcomeShown)
        }
    }
}
