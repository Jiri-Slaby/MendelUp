package cz.mendelup

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cz.mendelup.navigation.Destination
import cz.mendelup.navigation.NavGraph
import cz.mendelup.ui.activities.MainActivity
import cz.mendelup.ui.screens.mealplan.TestTagMealPlanEmptyState
import cz.mendelup.ui.theme.MendelUpTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runners.MethodSorters

/**
 * UI tests for MealPlan Screen
 * Tests meal plan display and empty state
 * 
 * See [testing documentation](http://d.android.com/tools/testing)
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@ExperimentalCoroutinesApi
@HiltAndroidTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class UITestsMealPlan {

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
    fun test_01_meal_plan_screen_is_displayed() {
        launchMealPlanScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            // Empty state should be visible (proves screen loaded)
            onNodeWithTag(TestTagMealPlanEmptyState).assertExists()
        }
    }

    // Priority: HIGH
    @Test
    fun test_02_empty_state_shows_message() {
        launchMealPlanScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            // Empty state message
            onNodeWithText("No meals planned", substring = true, ignoreCase = true).assertExists()
        }
    }

    // Priority: MEDIUM
    @Test
    fun test_03_empty_state_shows_hint() {
        launchMealPlanScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            // Hint to add from menu
            onNodeWithText("Add meals from Menu", substring = true, ignoreCase = true).assertExists()
        }
    }

    private fun launchMealPlanScreen() {
        composeRule.activity.setContent {
            MendelUpTheme {
                navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    startDestination = Destination.MealPlanScreen.route
                )
            }
        }
    }
}
