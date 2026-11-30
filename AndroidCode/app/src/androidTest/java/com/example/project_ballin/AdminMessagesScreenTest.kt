package com.example.project_ballin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tests that the admin can get to the Messages screen from the admin menu.
 * Starts on the admin menu itself, because the test-only "Sign-up as Admin"
 * button (adminSignin) was removed from the sign-up screen.
 * Uses a local message, so no database needed.
 */
@RunWith(AndroidJUnit4::class)
class AdminMessagesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val message = Message(
        senderID = "owner1", recipientID = "entrant1",
        content = "Fire ban this weekend", ID = "m1"
    )

    @Test
    fun navigate_to_admin_messages_screen_from_admin_menu() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            // Only the two screens this test needs, using the same routes as BallinApp
            NavHost(navController = navController, startDestination = "AdminMenu") {
                composable("AdminMenu") {
                    MainAdminMenu().AdminMenuScreen(navController, adminID = "admin1")
                }
                composable("AdminMessages") {
                    MessageListScreen().MessageList(navController, listOf(message), onDelete = {})
                }
            }
        }

        // The menu scrolls, so scroll to the button before tapping it
        composeTestRule
            .onNodeWithTag("adminMessagesButton")
            .performScrollTo()
            .assertExists()
            .performClick()

        // The Messages screen opened and shows the message
        composeTestRule.onNodeWithText("Messages").assertIsDisplayed()
        composeTestRule.onNodeWithTag("checkMessage${message.ID}").assertIsDisplayed()
    }
}
