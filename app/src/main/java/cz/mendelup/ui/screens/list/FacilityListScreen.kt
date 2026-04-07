package cz.mendelup.ui.screens.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cz.mendelup.model.Facility
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.ui.elements.BaseScreen
import cz.mendelup.ui.elements.LoadingScreen
import cz.mendelup.ui.elements.PlaceholderScreenContent

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@Composable
fun FacilityListScreen(
    navigation: INavigationRouter,
    viewModel: FacilityListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BaseScreen(
        topBarText = "MendelUp Facilities",
        showLoading = state.loading,
        actions = {
            IconButton(onClick = { navigation.navigateToMap() }) {
                Icon(Icons.Default.LocationOn, contentDescription = "Map")
            }
            IconButton(onClick = { navigation.navigateToMealPlan() }) {
                Icon(Icons.Default.DateRange, contentDescription = "Meal Plan")
            }
            IconButton(onClick = { navigation.navigateToNotes() }) {
                Icon(Icons.Default.Edit, contentDescription = "Notes")
            }
        },
        placeholderScreenContent = if (state.error != null) {
            PlaceholderScreenContent(
                image = null,
                title = "Error",
                text = "Failed to load facilities"
            )
        } else null
    ) { paddingValues ->
        if (state.facilities != null) {
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.facilities!!) { facility ->
                    FacilityItem(facility = facility, onClick = {
                        navigation.navigateToFacilityDetail(facility.id)
                    })
                }
            }
        }
    }
}

@Composable
fun FacilityItem(facility: Facility, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = facility.name, style = MaterialTheme.typography.titleMedium)
            Text(text = facility.nameEn, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
