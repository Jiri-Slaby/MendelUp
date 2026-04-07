package cz.mendelup.ui.screens.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import cz.mendelup.R
import cz.mendelup.model.Facility
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.ui.elements.BaseScreen

@OptIn(MapsComposeExperimentalApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    navigation: INavigationRouter,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Výchozí pozice - Mendelu Brno
    val defaultPosition = LatLng(49.204125, 16.614226)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultPosition, 15f)
    }
    
    val uiSettings by remember {
        mutableStateOf(
            MapUiSettings(
                zoomControlsEnabled = true,
                myLocationButtonEnabled = false,
                mapToolbarEnabled = true
            )
        )
    }
    
    // State pro BottomSheet
    var selectedFacility by remember { mutableStateOf<Facility?>(null) }
    val sheetState = rememberModalBottomSheetState()
    
    // Vlastní ikona markeru - vytvořit až po inicializaci mapy
    var markerIcon by remember { mutableStateOf<BitmapDescriptor?>(null) }

    BaseScreen(
        topBarText = "MendelUp Map",
        onBackClick = { navigation.returnBack() }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                uiSettings = uiSettings,
                cameraPositionState = cameraPositionState
            ) {
                // Inicializace ikony uvnitř GoogleMap scope
                MapEffect(Unit) { map ->
                    if (markerIcon == null) {
                        markerIcon = bitmapDescriptorFromVector(context, R.drawable.ic_food_marker)
                    }
                }
                
                // Markery pro jídelny
                state.facilities.forEach { facility ->
                    val location = state.facilityLocations[facility.id]
                    if (location != null) {
                        Marker(
                            state = MarkerState(position = location),
                            title = facility.name,
                            snippet = facility.nameEn,
                            icon = markerIcon,
                            onClick = {
                                selectedFacility = facility
                                true // Zabránit zobrazení info window
                            }
                        )
                    }
                }
            }
        }
        
        // BottomSheet s detailem facility
        if (selectedFacility != null) {
            ModalBottomSheet(
                onDismissRequest = { selectedFacility = null },
                sheetState = sheetState
            ) {
                FacilityBottomSheetContent(facility = selectedFacility!!)
            }
        }
    }
}

@Composable
fun FacilityBottomSheetContent(facility: Facility) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Název
        Text(
            text = facility.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = facility.nameEn,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Popis
        facility.description?.let { description ->
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        
        // Adresa
        facility.address?.let { address ->
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Adresa",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        // Kontakt
        facility.contact?.let { contact ->
            contact.phone?.let { phone ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Telefon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = phone,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            contact.email?.let { email ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            contact.website?.let { website ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Web",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = website,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        
        // Otevírací hodiny
        facility.openingHours?.let { hours ->
            Text(
                text = "Otevírací hodiny",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            OpeningHoursRow("Pondělí", hours.monday)
            OpeningHoursRow("Úterý", hours.tuesday)
            OpeningHoursRow("Středa", hours.wednesday)
            OpeningHoursRow("Čtvrtek", hours.thursday)
            OpeningHoursRow("Pátek", hours.friday)
            OpeningHoursRow("Sobota", hours.saturday)
            OpeningHoursRow("Neděle", hours.sunday)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun OpeningHoursRow(day: String, hours: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = day,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = hours ?: "—",
            style = MaterialTheme.typography.bodyMedium,
            color = if (hours == "zavřeno") MaterialTheme.colorScheme.error 
                    else MaterialTheme.colorScheme.onSurface
        )
    }
}

fun bitmapDescriptorFromVector(context: Context, vectorResId: Int): BitmapDescriptor {
    val vectorDrawable = ContextCompat.getDrawable(context, vectorResId)!!
    vectorDrawable.setBounds(0, 0, vectorDrawable.intrinsicWidth, vectorDrawable.intrinsicHeight)
    val bitmap = Bitmap.createBitmap(
        vectorDrawable.intrinsicWidth,
        vectorDrawable.intrinsicHeight,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    vectorDrawable.draw(canvas)
    return BitmapDescriptorFactory.fromBitmap(bitmap)
}
