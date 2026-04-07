package cz.mendelup.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import cz.mendelup.R

sealed class Destination(
    val route: String,
    val icon: ImageVector? = null,
    val titleResId: Int? = null
){
    object WelcomeScreen : Destination(route = "welcome")
    object MenuScreen : Destination(route = "menu", icon = Icons.Default.ShoppingCart, titleResId = R.string.nav_menu)
    object NotesScreen : Destination(route = "notes", icon = Icons.Default.Edit, titleResId = R.string.nav_notes)
    object AddNoteScreen : Destination(route = "add_note")
    object EditNoteScreen : Destination(route = "edit_note/{noteId}")
    object MapScreen : Destination(route = "map", icon = Icons.Default.Place, titleResId = R.string.nav_map)
    object MealPlanScreen : Destination(route = "meal_plan", icon = Icons.Default.DateRange, titleResId = R.string.nav_meal_plan)
    object InformationsScreen : Destination(route = "informations", icon = Icons.Default.Info, titleResId = R.string.nav_informations)
    object WarningsScreen : Destination(route = "warnings")
}
