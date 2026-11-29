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
import com.example.project_ballin.admin.adminui.NotificationListScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tests that the admin can get to the Notifications screen from the admin menu.
 * Starts on the admin menu itself, because the test-only "Sign-up as Admin"
 * button (adminSignin) was removed from the sign-up screen.
 * Uses a local notification, so no database needed.
 */
@RunWith(AndroidJUnit4::class)
class AdminNotificationScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val notification = Notification(
        content = "You won the lottery!", ID = "n1", recipientID = "entrant1"
    )

    @Test
    fun navigate_to_admin_notifications_screen_from_admin_menu() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            // Only the two screens this test needs, using the same routes as BallinApp
            NavHost(navController = navController, startDestination = "AdminMenu") {
                composable("AdminMenu") {
                    MainAdminMenu().AdminMenuScreen(navController, adminID = "admin1")
                }
                composable("AdminNotifications") {
                    NotificationListScreen().NotificationList(navController, listOf(notification), onDelete = {})
                }
            }
        }

        // The menu scrolls, so scroll to the button before tapping it
        composeTestRule
            .onNodeWithTag("adminNotificationsButton")
            .performScrollTo()
            .assertExists()
            .performClick()

        // The Notifications screen opened and shows the notification
        composeTestRule.onNodeWithText("Notifications").assertIsDisplayed()
        // Notification rows are tagged by their position in the list
        composeTestRule.onNodeWithTag("checkNotification1").assertIsDisplayed()
    }
}
