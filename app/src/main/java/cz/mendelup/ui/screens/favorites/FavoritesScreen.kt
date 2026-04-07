package cz.mendelup.ui.screens.favorites

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import cz.mendelup.navigation.INavigationRouter
import cz.mendelup.ui.elements.BaseScreen

@Composable
fun FavoritesScreen(
    navigation: INavigationRouter,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    BaseScreen(
        topBarText = "Favorites",
        onBackClick = { navigation.returnBack() }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(state.favoriteFoods) { food ->
                Text(text = food.foodName, modifier = Modifier.padding(8.dp))
            }
        }
    }
}
