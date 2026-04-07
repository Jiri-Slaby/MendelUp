package cz.mendelup

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cz.mendelup.navigation.Destination
import cz.mendelup.navigation.NavGraph
import cz.mendelup.ui.activities.MainActivity
import cz.mendelup.ui.theme.MendelUpTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import junit.framework.Assert.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runners.MethodSorters

/**
 * UI tests for Navigation
 * Tests bottom navigation bar and screen transitions
 * 
 * See [testing documentation](http://d.android.com/tools/testing)
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@ExperimentalCoroutinesApi
@HiltAndroidTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class UITestsNavigation {

    private lateinit var navController: NavHostController

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    // Priority: HIGH
    @Test
    fun test_01_bottom_navigation_exists() {
        launchMenuScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            // All navigation items should exist - filter by Tab role
            onNode(hasText("Menu") and hasAnyAncestor(hasTestTag("NavigationBar"))).assertExists()
            onNode(hasText("Notes") and hasAnyAncestor(hasTestTag("NavigationBar"))).assertExists()
            onNode(hasText("Map") and hasAnyAncestor(hasTestTag("NavigationBar"))).assertExists()
        }
    }

    // Priority: HIGH
    @Test
    fun test_02_navigate_to_notes_screen() {
        launchMenuScreen()
        with(composeRule) {
            waitForIdle()
            
            onNodeWithText("Notes", ignoreCase = true).performClick()
            waitForIdle()
            Thread.sleep(500)
            
            val route = navController.currentBackStackEntry?.destination?.route
            assertTrue(route == Destination.NotesScreen.route)
        }
    }

    // Priority: HIGH
    @Test
    fun test_03_navigate_to_map_screen() {
        launchMenuScreen()
        with(composeRule) {
            waitForIdle()
            
            onNodeWithText("Map", ignoreCase = true).performClick()
            waitForIdle()
            Thread.sleep(500)
            
            val route = navController.currentBackStackEntry?.destination?.route
            assertTrue(route == Destination.MapScreen.route)
        }
    }

    // Priority: HIGH
    @Test
    fun test_04_navigate_to_meal_plan_screen() {
        launchMenuScreen()
        with(composeRule) {
            waitForIdle()
            
            onNodeWithText("Meal plan", ignoreCase = true).performClick()
            waitForIdle()
            Thread.sleep(500)
            
            val route = navController.currentBackStackEntry?.destination?.route
            assertTrue(route == Destination.MealPlanScreen.route)
        }
    }

    // Priority: MEDIUM
    @Test
    fun test_05_navigate_back_to_menu_from_notes() {
        launchMenuScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            // Go to Notes
            onNodeWithText("Notes", ignoreCase = true).performClick()
            waitForIdle()
            Thread.sleep(500)
            
            // Go back to Menu
            onNodeWithText("Menu", ignoreCase = true).performClick()
            waitForIdle()
            Thread.sleep(1000)
            
            val route = navController.currentBackStackEntry?.destination?.route
            assertTrue(route == Destination.MenuScreen.route)
        }
    }

    private fun launchMenuScreen() {
        composeRule.activity.setContent {
            MendelUpTheme {
                navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    startDestination = Destination.MenuScreen.route
                )
            }
        }
    }
}
