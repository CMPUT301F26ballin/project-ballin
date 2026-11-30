package com.example.project_ballin

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.owner.ownerUI.OwnerReservationScreen
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.lang.Thread.sleep

class ReservationScreenTests {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var reservationScreen: ReservationDetailScreen
    private lateinit var reservationTest1: Reservation
    private lateinit var reservationTest2: Reservation
    private lateinit var reservationTest3: Reservation


    @Before
    fun setUp(){
        reservationScreen = ReservationDetailScreen()
        reservationTest1 = Reservation(
            "1",
            mutableListOf(System.currentTimeMillis()+(60000*60*24),System.currentTimeMillis()+(60000*60*24)),
            userID = "1",
            cancelled = false,
            "1"
        )
        reservationTest2 = Reservation(
            "1",
            mutableListOf(System.currentTimeMillis()-(60000*60*24),System.currentTimeMillis()-(60000*60*24)),
            userID = "1",
            cancelled = false,
            "2"
        )
        reservationTest3 = Reservation(
            "1",
            mutableListOf(System.currentTimeMillis()+(60000*60*24),System.currentTimeMillis()+(60000*60*24)),
            userID = "1",
            cancelled = true,
            "3"
        )
    }

    @Test
    fun testActiveReservations(){
        var reservation = reservationTest1
        composeTestRule.setContent { reservationScreen.ReservationDetailScreen(
            navController = rememberNavController(),
            res = reservation,
            ownerID = "1",
            onCancel = {reservation.cancelled = true},
            onGetEntrant = { Entrant("John", "Ballin", userID = it)},
            onGetCampsite = { Campsite ("Test1", ID = it!!)}
        ) }

        composeTestRule
            .onNodeWithText("Name: John Ballin")
            .assertExists()

        composeTestRule
            .onNodeWithTag("messageUser")
            .assertExists()

        composeTestRule
            .onNodeWithTag("rejectButton")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Cancel Button")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Confirm Action Dialog")
            .assertExists()
            .performClick()

        sleep(5000)

        assert(reservation.cancelled == true)
    }

    @Test
    fun testPastReservation(){
        composeTestRule.setContent { reservationScreen.ReservationDetailScreen(
            navController = rememberNavController(),
            res = reservationTest2,
            ownerID = "1",
            onCancel = {reservationTest2.cancelled = true},
            onGetEntrant = { Entrant("John", "Ballin", userID = it)},
            onGetCampsite = { Campsite ("Test1", ID = it!!)}
        ) }

        composeTestRule
            .onNodeWithText("Name: John Ballin")
            .assertExists()

        composeTestRule
            .onNodeWithTag("messageUser")
            .assertExists()

        composeTestRule
            .onNodeWithTag("rejectButton")
            .assertDoesNotExist()

    }

    @Test
    fun testCancelledReservation(){
        composeTestRule.setContent { reservationScreen.ReservationDetailScreen(
            navController = rememberNavController(),
            res = reservationTest3,
            ownerID = "1",
            onCancel = {reservationTest3.cancelled = true},
            onGetEntrant = { Entrant("John", "Ballin", userID = it)},
            onGetCampsite = { Campsite ("Test1", ID = it!!)}
        ) }

        composeTestRule
            .onNodeWithText("Name: John Ballin")
            .assertExists()

        composeTestRule
            .onNodeWithTag("messageUser")
            .assertExists()

        composeTestRule
            .onNodeWithTag("rejectButton")
            .assertDoesNotExist()

    }

}