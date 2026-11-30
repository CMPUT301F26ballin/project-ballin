package com.example.project_ballin

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.entrant.entantui.PastReservationScreen
import com.example.project_ballin.reusableui.InputDetails
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EntrantEditProfileTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var entrant: Entrant
    private lateinit var entrantList: EntrantList

    @Before
    fun setUp() {
        entrant = Entrant()
        entrantList = EntrantList()
        entrantList.addEntrant(entrant)
    }

    private fun showScreen() {
        composeTestRule.setContent {
            InputDetails(
                navController = rememberNavController(),
                viewModel = viewModel(),
                mode = "edit"
            )
        }
    }

    @Test
    fun editFirstName(){
        showScreen()

        val initialName = entrant.firstName

        composeTestRule
            .onNodeWithTag("First Name")
            .performTextInput("${entrant.firstName} reginald")

        composeTestRule
            .onNodeWithTag("Save Changes")
            .performClick()

        assert(entrant.firstName == "${initialName} reginald}")
        assert(entrant.firstName != initialName)
    }

    @Test
    fun editLastName(){
        showScreen()

        val initialName = entrant.lastName

        composeTestRule
            .onNodeWithTag("Last Name")
            .performTextInput("${entrant.lastName} gordon")

        composeTestRule
            .onNodeWithTag("Save Changes")
            .performClick()

        assert(entrant.lastName == "${initialName} gordon}")
        assert(entrant.lastName != initialName)
    }

    @Test
    fun editEmail(){
        showScreen()

        val initialEmail = entrant.email

        composeTestRule
            .onNodeWithTag("Email")
            .performTextInput("${entrant.email}@cavendish.com")

        composeTestRule
            .onNodeWithTag("Save Changes")
            .performClick()

        assert(entrant.email == "${initialEmail}@cavendish.com")
        assert(entrant.email != initialEmail)
    }

    @Test
    fun editPhone(){
        showScreen()

        val initialPhone = entrant.phoneNum.toInt()

        composeTestRule
            .onNodeWithTag("Phone Number")
            .performTextInput((entrant.phoneNum.toInt() + 5).toString())

        composeTestRule
            .onNodeWithTag("Save Changes")
            .performClick()

        assert(entrant.email == (initialPhone + 5).toString())
        assert(entrant.email != initialPhone.toString())
    }

    @Test
    fun editNotif(){
        showScreen()

        val initialNotifState = entrant.enableNotifications

        composeTestRule
            .onNodeWithTag("Receive Notifications")
            .performClick()

        composeTestRule
            .onNodeWithTag("Save Changes")
            .performClick()

        assert(entrant.enableNotifications != initialNotifState)
    }

    @Test
    fun deleteAccount(){
        showScreen()

        composeTestRule
            .onNodeWithTag("Delete Profile")
            .performClick()

        composeTestRule
            .onNodeWithTag("Confirm")
            .performClick()

        assert(entrantList.getEntrant(entrant.userID) == null)
    }
}