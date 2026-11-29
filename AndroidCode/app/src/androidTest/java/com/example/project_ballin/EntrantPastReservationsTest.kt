package com.example.project_ballin

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.Campsite
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.entrant.entantui.ActiveReservationScreen
import com.example.project_ballin.entrant.entantui.PastReservationScreen
import com.example.project_ballin.lottery.Lottery
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EntrantPastReservationsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val day = 24L * 60 * 60 * 1000
    private val now = System.currentTimeMillis()
    private val campsites = mutableListOf<Campsite>()
    private val pastReservations = mutableListOf<Reservation>()
    private val cancelledReservations = mutableListOf<Reservation>()

    private lateinit var entrant: Entrant
    private lateinit var campsite1: Campsite
    private lateinit var campsite2: Campsite

    @Before
    fun setUp() {
        entrant = Entrant()
        campsite1 = Campsite(
            "Waterton Campground 1",
            "1",
            1.0,
            1.0,
            "OnePlace",
            mutableListOf("One", "1")
        )
        campsite2 = Campsite(
            "Waterton Campground 2",
            "2",
            1.0,
            1.0,
            "OnePlace",
            mutableListOf("One", "1")
        )
        campsites.add(campsite1)
        campsites.add(campsite2)
    }

    private fun showScreen() {
        composeTestRule.setContent {
            PastReservationScreen().PastReservations(
                rememberNavController(),
                entrant = entrant,
                getCampsite = { campsiteID -> campsites.find { it.ID == campsiteID } },
                getPastReservations = { pastReservations.toList() },
                getCancelledReservations = { cancelledReservations.toList() },
            )
        }
    }

    private fun addPastReservation() {
        pastReservations.add(
            Reservation(
                campsite1.ID,
                listOf(now - 10 * day, now + 12 * day),
                entrant.userID,
                false,
                "1")
        )
    }

    private fun addCancelledReservation(){
        cancelledReservations.add(
            Reservation(campsite2.ID,
                listOf(now + 10 * day, now + 12 * day),
                entrant.userID,
                true,
                "2")
        )
    }

    //past reservations are shown on screen
    @Test
    fun pastReservationIsShown() {
        addPastReservation()
        showScreen()

        composeTestRule
            .onNodeWithTag("Past Reservation Card")
            .assertExists()

        composeTestRule
            .onNodeWithText("Waterton Campground 1", substring = true)
            .assertExists()
    }

    //canceled reservations are shown on screen
    @Test
    fun cancelledReservationIsShown() {
        addCancelledReservation()
        showScreen()

        composeTestRule
            .onNodeWithTag("Cancelled Reservation Card")
            .assertExists()

        composeTestRule
            .onNodeWithText("Waterton Campground 2", substring = true)
            .assertExists()
    }
}