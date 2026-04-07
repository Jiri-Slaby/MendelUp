package cz.mendelup.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import cz.mendelup.model.MenuItem
import cz.mendelup.model.News
import cz.mendelup.model.Warning
import cz.mendelup.model.database.PlannedMeal

class NavigationRouterImpl(private val navController: NavController) : INavigationRouter {

    override fun getNavController(): NavController = navController

    override fun returnBack() {
        navController.popBackStack()
    }

    override fun navigateToFacilityDetail(facilityId: Int) {
        navController.navigate(FacilityDetailDestination(facilityId))
    }

    override fun navigateToMealDetail(menuItem: MenuItem) {
        navController.navigate(
            MealDetailDestination(
                mealId = menuItem.meal.id,
                mealNameCz = menuItem.meal.localizedAttributes?.cz?.name,
                mealNameEn = menuItem.meal.localizedAttributes?.en?.name,
                categoryCz = menuItem.meal.category?.localizedAttributes?.cz?.name,
                categoryEn = menuItem.meal.category?.localizedAttributes?.en?.name,
                allergenIds = menuItem.meal.allergenIds?.joinToString(","),
                imageIds = menuItem.meal.imageIds?.joinToString(","),
                priceStudent = menuItem.price?.student,
                priceExternal = menuItem.price?.external,
                priceTeacher = menuItem.price?.teacher,
                available = menuItem.available
            )
        )
    }
    
    override fun navigateToPlannedMealDetail(meal: PlannedMeal) {
        navController.navigate(
            MealDetailDestination(
                mealId = meal.mealId,
                mealNameCz = meal.mealName,
                mealNameEn = meal.mealNameEn,
                categoryCz = meal.categoryName,
                categoryEn = meal.categoryNameEn,
                allergenIds = meal.allergenIds,
                imageIds = null,
                priceStudent = meal.priceStudent,
                priceExternal = meal.priceExternal,
                priceTeacher = null,
                available = true
            )
        )
    }

    override fun navigateToNewsDetail(news: News) {
        navController.navigate(
            NewsDetailDestination(
                newsId = news.id,
                titleCz = news.localizedAttributes?.cz?.title,
                titleEn = news.localizedAttributes?.en?.title,
                textCz = news.localizedAttributes?.cz?.text,
                textEn = news.localizedAttributes?.en?.text,
                imageUrl = news.titleImageUrl,
                created = news.created
            )
        )
    }

    override fun navigateToMenu() {
        navController.navigate(Destination.MenuScreen.route)
    }

    override fun navigateToNotes() {
        navController.navigate(Destination.NotesScreen.route)
    }

    override fun navigateToAddNote() {
        navController.navigate(Destination.AddNoteScreen.route)
    }

    override fun navigateToEditNote(noteId: Long) {
        navController.navigate("edit_note/$noteId")
    }

    override fun navigateToMap() {
        navController.navigate(Destination.MapScreen.route)
    }

    override fun navigateToMealPlan() {
        navController.navigate(Destination.MealPlanScreen.route)
    }

    override fun navigateToInformations() {
        navController.navigate(Destination.InformationsScreen.route)
    }

    override fun navigateToWarnings() {
        navController.navigate(Destination.WarningsScreen.route)
    }

    override fun navigateToWarningDetail(warning: Warning) {
        navController.navigate(
            WarningDetailDestination(
                warningId = warning.id,
                titleCz = warning.localizedAttributes?.cz?.title,
                titleEn = warning.localizedAttributes?.en?.title,
                descriptionCz = warning.localizedAttributes?.cz?.description,
                descriptionEn = warning.localizedAttributes?.en?.description,
                date = warning.date ?: warning.created,
                triggeredByFullName = warning.triggeredByFullName
            )
        )
    }
}
