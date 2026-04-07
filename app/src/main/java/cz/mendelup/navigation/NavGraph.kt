package cz.mendelup.navigation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import cz.mendelup.ui.screens.addnote.AddNoteScreen
import cz.mendelup.ui.screens.detail.FacilityDetailScreen
import cz.mendelup.ui.screens.editnote.EditNoteScreen
import cz.mendelup.ui.screens.informations.InformationsScreen
import cz.mendelup.ui.screens.map.MapScreen
import cz.mendelup.ui.screens.mealdetail.MealDetailScreen
import cz.mendelup.ui.screens.mealplan.MealPlanScreen
import cz.mendelup.ui.screens.menu.MenuScreen
import cz.mendelup.ui.screens.newsdetail.NewsDetailScreen
import cz.mendelup.ui.screens.notes.NotesScreen
import cz.mendelup.ui.screens.warningdetail.WarningDetailScreen
import cz.mendelup.ui.screens.warnings.WarningsScreen
import cz.mendelup.ui.screens.welcome.WelcomeScreen

@ExperimentalFoundationApi
@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    navigation: INavigationRouter = remember { NavigationRouterImpl(navController) },
    startDestination: String
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavigationItems = listOf(
        Destination.MenuScreen,
        Destination.NotesScreen,
        Destination.MapScreen,
        Destination.MealPlanScreen,
        Destination.InformationsScreen
    )

    val showBottomBar = bottomNavigationItems.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            // Only show bottom bar on main screens
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier.testTag("NavigationBar"),
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    bottomNavigationItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = null) },
                            label = { Text(stringResource(screen.titleResId!!)) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp)
        ) {

            composable(Destination.WelcomeScreen.route) {
                WelcomeScreen(
                    onGetStarted = {
                        navController.navigate(Destination.MenuScreen.route) {
                            popUpTo(Destination.WelcomeScreen.route) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(Destination.MenuScreen.route) {
                MenuScreen(navigation = navigation)
            }

            composable(Destination.NotesScreen.route) {
                NotesScreen(navigation = navigation)
            }

            composable(Destination.AddNoteScreen.route) {
                AddNoteScreen(navigation = navigation)
            }

            composable(
                route = Destination.EditNoteScreen.route,
                arguments = listOf(
                    androidx.navigation.navArgument("noteId") {
                        type = androidx.navigation.NavType.LongType
                    }
                )
            ) {
                EditNoteScreen(navigation = navigation)
            }

            composable(Destination.MapScreen.route) {
                MapScreen(navigation = navigation)
            }

            composable(Destination.MealPlanScreen.route) {
                MealPlanScreen(navigation = navigation)
            }

            composable(Destination.InformationsScreen.route) {
                InformationsScreen(navigation = navigation)
            }

            composable<FacilityDetailDestination> { backStackEntry ->
                val destination = backStackEntry.toRoute<FacilityDetailDestination>()
                FacilityDetailScreen(
                    navigation = navigation,
                    destination = destination
                )
            }

            composable<MealDetailDestination> { backStackEntry ->
                val destination = backStackEntry.toRoute<MealDetailDestination>()
                MealDetailScreen(
                    navigation = navigation,
                    destination = destination
                )
            }

            composable<NewsDetailDestination> { backStackEntry ->
                val destination = backStackEntry.toRoute<NewsDetailDestination>()
                NewsDetailScreen(
                    navigation = navigation,
                    destination = destination
                )
            }

            composable(Destination.WarningsScreen.route) {
                WarningsScreen(navigation = navigation)
            }

            composable<WarningDetailDestination> { backStackEntry ->
                val destination = backStackEntry.toRoute<WarningDetailDestination>()
                WarningDetailScreen(
                    navigation = navigation,
                    destination = destination
                )
            }
        }
    }
}
