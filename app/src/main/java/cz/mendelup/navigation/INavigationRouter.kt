package cz.mendelup.navigation

import androidx.navigation.NavController
import cz.mendelup.model.MenuItem
import cz.mendelup.model.News
import cz.mendelup.model.Warning
import cz.mendelup.model.database.PlannedMeal

interface INavigationRouter {
    fun getNavController(): NavController
    fun returnBack()

    fun navigateToFacilityDetail(facilityId: Int)
    fun navigateToMealDetail(menuItem: MenuItem)
    fun navigateToPlannedMealDetail(meal: PlannedMeal)
    fun navigateToNewsDetail(news: News)
    fun navigateToWarnings()
    fun navigateToWarningDetail(warning: Warning)
    fun navigateToMenu()
    fun navigateToNotes()
    fun navigateToAddNote()
    fun navigateToEditNote(noteId: Long)
    fun navigateToMap()
    fun navigateToMealPlan()
    fun navigateToInformations()

}
