package cz.mendelup.ui.screens.map

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import cz.mendelup.model.FacilityListResponse
import cz.mendelup.utils.AssetsReader
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadFacilitiesFromAssets()
    }

    private fun loadFacilitiesFromAssets() {
        viewModelScope.launch {
            try {
                val facilities = withContext(Dispatchers.IO) {
                    val jsonString = AssetsReader.readJsonFromAssets(context, "facilities.json")
                    val response = AssetsReader.parseJson<FacilityListResponse>(jsonString)
                    response.items
                }
                
                val locations = facilities.associate { facility ->
                    facility.id to (facility.location?.let { 
                        LatLng(it.lat, it.lon) 
                    } ?: LatLng(0.0, 0.0))
                }
                
                _uiState.update {
                    it.copy(facilities = facilities, facilityLocations = locations)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
