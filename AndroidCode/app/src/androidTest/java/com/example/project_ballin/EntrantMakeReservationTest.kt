package com.example.project_ballin

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.testing.TestNavHostController
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.entrant.entantui.EntrantConfirmBooking
import com.example.project_ballin.lottery.Lottery
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EntrantMakeReservationTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var navController: TestNavHostController
    private lateinit var entrant: Entrant
    private lateinit var campsite: Campsite
    private lateinit var lottery: Lottery
    private val reservations = mutableListOf<Reservation>()

    private val day = 24L * 60 * 60 * 1000
    private val now = System.currentTimeMillis()

    private val chosenDates = listOf(
        now + 4 * day,
        now + 5 * day,
        now + 6 * day
    )

    @Before
    fun setUp() {
        entrant = Entrant()
        campsite = Campsite(
        "Waterton Campground 1",
            "1",
            1.0,
            1.0,
            "OnePlace",
            mutableListOf("One", "1")
        )

        lottery = Lottery(
            lotteryID = "2",
            lotteryOwnerID = "3",
            numWinners = 1,
            associatedSites = mutableListOf(campsite.ID),
            winners = mutableListOf(entrant.userID),
        )
    }

    private fun showScreen(
    ) {
        composeTestRule.setContent {
            val context = LocalContext.current
            navController = remember {
                TestNavHostController(context).apply {
                    navigatorProvider.addNavigator(ComposeNavigator())
                }
            }
            NavHost(navController, startDestination = "screen") {
                composable("screen") {
                    EntrantConfirmBooking().ConfirmBooking(
                    navController, campsite, entrant, chosenDates, lottery,
                    onAddReservation = { reservations.add(it) },
                    onBooked = { lottery, entrant -> Unit }
                )
                }
                composable("bookingConfirmationScreen/{reservationID}") { }
            }
        }
    }



    //Test that the campsite name is shown (and other details)
    @Test
    fun bookingDetailsAreShown() {
        showScreen()
        composeTestRule
            .onNodeWithText("Campsite: Waterton Campground 1")
            .assertExists()

        composeTestRule
            .onNodeWithText("Location: OnePlace")
            .assertExists()
    }


    //Make sure user needs to click accept rules checkbox before booking
    @Test
    fun confirmButtonIsDisabledUntilRulesAreAccepted() {
        showScreen()

        composeTestRule
            .onNodeWithTag("confirmBookingButton")
            .assertIsNotEnabled()
        composeTestRule
            .onNodeWithTag("rulesCheckbox")
            .performClick()
        composeTestRule
            .onNodeWithTag("confirmBookingButton")
            .assertIsEnabled()
    }

    //Make sure reservation is created
    @Test
    fun confirmingCreatesReservationAndShowsConfirmation() {
        showScreen()

        composeTestRule
            .onNodeWithTag("rulesCheckbox")
            .performClick()

        composeTestRule
            .onNodeWithTag("confirmBookingButton")
            .performClick()

        assert(reservations.size == 1)
        assert(reservations.first().campsiteID == campsite.ID)
        assert(entrant.userID == reservations.first().userID)
        assert(chosenDates == reservations.first().dates)
        assert(!reservations.first().cancelled)

        val entry = navController.currentBackStackEntry
        assert("bookingConfirmationScreen/{reservationID}" == entry?.destination?.route)
        assert(reservations.first().resID == entry?.arguments?.getString("reservationID"))
    }
}