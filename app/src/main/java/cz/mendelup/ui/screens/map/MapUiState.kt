package cz.mendelup.ui.screens.map

import com.google.android.gms.maps.model.LatLng
import cz.mendelup.model.Facility

data class MapUiState(
    val facilities: List<Facility> = emptyList(),
    val facilityLocations: Map<Int, LatLng> = emptyMap() // Map Facility ID to LatLng
)
