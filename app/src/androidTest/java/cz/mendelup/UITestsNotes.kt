package cz.mendelup

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cz.mendelup.navigation.Destination
import cz.mendelup.navigation.NavGraph
import cz.mendelup.ui.activities.MainActivity
import cz.mendelup.ui.screens.addnote.TestTagAddNoteSaveButton
import cz.mendelup.ui.screens.addnote.TestTagAddNoteTextField
import cz.mendelup.ui.screens.notes.TestTagNotesEmptyState
import cz.mendelup.ui.screens.notes.TestTagNotesFab
import cz.mendelup.ui.screens.notes.TestTagNotesLazyList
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
 * UI tests for Notes Screen
 * Tests note list display, empty state, adding notes
 * Note: Camera tests are excluded as per requirement
 * 
 * See [testing documentation](http://d.android.com/tools/testing)
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@ExperimentalCoroutinesApi
@HiltAndroidTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class UITestsNotes {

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
    fun test_01_notes_screen_empty_state_is_displayed() {
        launchNotesScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(1000)
            
            // When no notes exist, empty state text should be shown
            onNodeWithText("No notes yet", substring = true, ignoreCase = true).assertExists()
        }
    }

    // Priority: HIGH
    @Test
    fun test_02_notes_fab_is_displayed() {
        launchNotesScreen()
        with(composeRule) {
            waitForIdle()
            
            onNodeWithTag(TestTagNotesFab).assertExists()
            onNodeWithTag(TestTagNotesFab).assertIsDisplayed()
            
            Thread.sleep(500)
        }
    }

    // Priority: HIGH
    @Test
    fun test_03_click_fab_navigates_to_add_note() {
        launchNotesScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            onNodeWithTag(TestTagNotesFab).performClick()
            waitForIdle()
            Thread.sleep(1000)
            
            // Verify we're on add note screen by checking for text field
            onNodeWithTag(TestTagAddNoteTextField).assertExists()
        }
    }

    // Priority: HIGH
    @Test
    fun test_04_add_note_screen_has_text_field() {
        launchAddNoteScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            // Text field for note content should exist
            onNodeWithTag(TestTagAddNoteTextField).assertExists()
            onNodeWithTag(TestTagAddNoteTextField).assertIsDisplayed()
        }
    }

    // Priority: HIGH
    @Test
    fun test_05_add_note_screen_has_save_button() {
        launchAddNoteScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            // Save button should exist
            onNodeWithTag(TestTagAddNoteSaveButton).assertExists()
        }
    }

    // Priority: HIGH
    @Test
    fun test_06_can_type_in_note_text_field() {
        launchAddNoteScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            val testText = "Test note content"
            onNodeWithTag(TestTagAddNoteTextField).performTextInput(testText)
            waitForIdle()
            
            // Verify text was entered
            onNodeWithTag(TestTagAddNoteTextField).assertTextContains(testText)
        }
    }

    // Priority: HIGH
    @Test
    fun test_07_save_note_and_verify_in_list() {
        launchAddNoteScreen()
        with(composeRule) {
            waitForIdle()
            Thread.sleep(500)
            
            val testText = "My test note for verification"
            onNodeWithTag(TestTagAddNoteTextField).performTextInput(testText)
            waitForIdle()
            
            // Click save
            onNodeWithTag(TestTagAddNoteSaveButton).performClick()
            waitForIdle()
            Thread.sleep(1000)
            
            // Should navigate back to notes list and show the note
            onNodeWithText("My test note", substring = true).assertExists()
        }
    }

    private fun launchNotesScreen() {
        composeRule.activity.setContent {
            MendelUpTheme {
                navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    startDestination = Destination.NotesScreen.route
                )
            }
        }
    }

    private fun launchAddNoteScreen() {
        composeRule.activity.setContent {
            MendelUpTheme {
                navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    startDestination = Destination.AddNoteScreen.route
                )
            }
        }
    }
}
