package cz.mendelup

import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cz.mendelup.navigation.Destination
import cz.mendelup.navigation.NavGraph
import cz.mendelup.ui.activities.MainActivity
import cz.mendelup.ui.screens.welcome.TestTagWelcomeGetStartedButton
import cz.mendelup.ui.screens.welcome.TestTagWelcomeTitle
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
 * UI tests for Welcome Screen
 * Tests the onboarding flow and navigation
 * 
 * See [testing documentation](http://d.android.com/tools/testing)
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@ExperimentalCoroutinesApi
@HiltAndroidTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class UITestsWelcome {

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
    fun test_01_welcome_screen_title_is_displayed() {
        launchWelcomeScreen()
        with(composeRule) {
            onNodeWithTag(TestTagWelcomeTitle).assertExists()
            onNodeWithTag(TestTagWelcomeTitle).assertIsDisplayed()
            
            Thread.sleep(500)   // For better visibility during demo
        }
    }

    // Priority: HIGH
    @Test
    fun test_02_welcome_screen_get_started_button_is_displayed() {
        launchWelcomeScreen()
        with(composeRule) {
            onNodeWithTag(TestTagWelcomeGetStartedButton).assertExists()
            onNodeWithTag(TestTagWelcomeGetStartedButton).assertIsDisplayed()
            
            Thread.sleep(500)
        }
    }

    // Priority: HIGH
    @Test
    fun test_03_click_get_started_navigates_to_menu() {
        launchWelcomeScreen()
        with(composeRule) {
            onNodeWithTag(TestTagWelcomeGetStartedButton).assertIsDisplayed()
            onNodeWithTag(TestTagWelcomeGetStartedButton).performClick()
            
            waitForIdle()
            Thread.sleep(500)
            
            val route = navController.currentBackStackEntry?.destination?.route
            assertTrue(route == Destination.MenuScreen.route)
        }
    }

    // Priority: MEDIUM
    @Test
    fun test_04_welcome_screen_shows_all_features() {
        launchWelcomeScreen()
        with(composeRule) {
            // Check that feature descriptions are visible
            onNodeWithText("Daily Menu", substring = true).assertExists()
            onNodeWithText("Meal Planning", substring = true).assertExists()
            onNodeWithText("Find Canteens", substring = true).assertExists()
            onNodeWithText("Smart Notes", substring = true).assertExists()
            
            Thread.sleep(500)
        }
    }

    private fun launchWelcomeScreen() {
        composeRule.activity.setContent {
            MendelUpTheme {
                navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    startDestination = Destination.WelcomeScreen.route
                )
            }
        }
    }
}
