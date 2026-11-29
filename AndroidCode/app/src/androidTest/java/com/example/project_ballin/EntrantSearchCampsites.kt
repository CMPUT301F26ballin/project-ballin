package com.example.project_ballin

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.entrant.entantui.EntrantBrowseCampsites
import com.example.project_ballin.entrant.entantui.EntrantLeaveCampsiteReview
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class EntrantSearchCampsites {
    @get:Rule
    val composeTestRule = createComposeRule()
    private val campsites = mutableListOf<Campsite>()
    private lateinit var entrant: Entrant
    private lateinit var campsite1: Campsite
    private lateinit var campsite2: Campsite

    private fun utcMillis(date: LocalDate) =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    @Before
    fun setUp() {
        entrant = Entrant()
        campsite1 = Campsite(
            "Waterton Campground 1",
            "1",
            1.0,
            1.0,
            "OnePlace",
            mutableListOf("One", "1"),
            occupancy = 1,
        )
        campsite2 = Campsite(
            "Waterton Campground 2",
            "2",
            2.0,
            2.0,
            "TwoPlace",
            mutableListOf("Two", "2"),
            occupancy = 2,
        )
        campsites.add(campsite1)
        campsites.add(campsite2)
    }

    private fun showScreen() {
        composeTestRule.setContent {
            EntrantBrowseCampsites().EntrantBrowseCampsites(
                rememberNavController(),
                getCampsites = { campsites },
                entrant.userID
            )
        }
    }


    @Test
    fun searchForCampsites(){
        showScreen()

        composeTestRule
            .onNodeWithTag("Search Bar")
            .assertExists()
            .performTextInput("Waterton")

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite1.name}")
            .assertExists()
    }

    @Test
    fun useNumGuestFilters(){
        showScreen()

        composeTestRule
            .onNodeWithTag("Filters Button")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Occupancy Filter")
            .assertExists()
            .performTextInput("2")

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite2.name}")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite1.name}")
            .assertDoesNotExist()

    }

    @Test
    fun useLocationFilters(){
        showScreen()

        composeTestRule
            .onNodeWithTag("Filters Button")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Location Filter")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Location Chip: ${campsite2.locationName}")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite1.name}")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite2.name}")
            .assertExists()
    }

    @Test
    fun useDateFilters(){
        showScreen()

        composeTestRule
            .onNodeWithTag("Filters Button")
            .performClick()
        composeTestRule
            .onNodeWithTag("Date Filter")
            .assertExists()
            .performClick()
        composeTestRule
            .onNodeWithTag("Date Picker")
            .assertExists()
    }

    @Test
    fun clearFilters() {
        showScreen()

        composeTestRule
            .onNodeWithTag("Filters Button")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Occupancy Filter")
            .assertExists()
            .performTextInput("2")

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite2.name}")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite1.name}")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithTag("Clear Filters")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite1.name}")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Campsite: ${campsite2.name}")
            .assertExists()

    }
}