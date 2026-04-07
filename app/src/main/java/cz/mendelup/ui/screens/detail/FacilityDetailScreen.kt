package cz.mendelup.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cz.mendelup.navigation.FacilityDetailDestination
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.ui.elements.BaseScreen

@Composable
fun FacilityDetailScreen(
    navigation: INavigationRouter,
    destination: FacilityDetailDestination,
    viewModel: FacilityDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BaseScreen(
        topBarText = state.facility?.name ?: "Detail",
        onBackClick = { navigation.returnBack() },
        showLoading = state.loading
    ) { paddingValues ->
        state.facility?.let { facility ->
            Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {
                Text(text = facility.name, style = MaterialTheme.typography.headlineMedium)
                Text(text = facility.nameEn, style = MaterialTheme.typography.titleMedium)
                // Add more details here (menu, opening hours, etc.)
            }
        }
    }
}
