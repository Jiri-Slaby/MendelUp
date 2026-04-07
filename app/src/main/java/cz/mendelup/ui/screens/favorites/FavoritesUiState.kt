package cz.mendelup.ui.screens.favorites

import cz.mendelup.model.database.FavoriteFood

data class FavoritesUiState(
    val favoriteFoods: List<FavoriteFood> = emptyList()
)
