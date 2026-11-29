package com.example.project_ballin

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.Campsite
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.entrant.entantui.ActiveReservationScreen
import com.example.project_ballin.entrant.entantui.EntrantBrowseReservations
import com.example.project_ballin.entrant.entantui.PastReservationScreen
import com.example.project_ballin.lottery.Lottery
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EntrantBrowseReservationsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val day = 24L * 60 * 60 * 1000
    private val now = System.currentTimeMillis()
    private val campsites = mutableListOf<Campsite>()

    private val lotteries = mutableListOf<Lottery>()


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

    private val declined = mutableListOf<Pair<String, String>>()

    private fun showScreen() {
        composeTestRule.setContent {
            EntrantBrowseReservations().BrowseReservations(
                rememberNavController(),
                getCampsite = { id -> campsites.find { it.ID == id } },
                entrant = entrant,
                getLotteries = { lotteries.toList() },
                onLeaveLottery = { lotteryID, userID ->
                    lotteries.find { it.lotteryID == lotteryID }?.let {
                        it.winners.remove(userID)
                        it.losers.remove(userID)
                    }
                },
                onDeclineWinning = { lotteryID, userID -> declined.add(lotteryID to userID) }
            )
        }
    }

    private fun addWonLottery() {
        lotteries.add(
            Lottery(
                mutableListOf(entrant.userID),
                1,
                1,
                now - 10 * day,
                now -2 * day,
                now - 1 * day,
                now + 1 * day,
                mutableListOf(campsite1.ID),
                "1",
                "1",
                false,
                mutableListOf(),
                mutableListOf(entrant.userID),
                mutableListOf(),
                true
            )
        )
    }

    private fun addLostLottery(){
        lotteries.add(
            Lottery(
                mutableListOf(entrant.userID),
                1,
                1,
                now - 10 * day,
                now -2 * day,
                now - 1 * day,
                now + 1 * day,
                mutableListOf(campsite2.ID),
                "2",
                "1",
                false,
                mutableListOf(),
                mutableListOf(),
                mutableListOf(entrant.userID),
                true
            )
        )
    }

    //won lotteries are shown on screen
    @Test
    fun wonLotteryIsShown() {
        addWonLottery()
        showScreen()

        composeTestRule
            .onNodeWithTag("Won Lottery Card")
            .assertExists()

        composeTestRule
            .onNodeWithText("Waterton Campground 1", substring = true)
            .assertExists()
    }

    //lost lotteries are shown on screen
    @Test
    fun lostLotteryIsShown() {
        addLostLottery()
        showScreen()

        composeTestRule
            .onNodeWithTag("Lost Lottery Card")
            .assertExists()

        composeTestRule
            .onNodeWithText("Waterton Campground 2", substring = true)
            .assertExists()
    }

    //lost lotteries can be dismissed from screen
    @Test
    fun dismissLostLottery(){
        addLostLottery()
        showScreen()

        composeTestRule
            .onNodeWithTag("Dismiss Button")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Lost Lottery Card")
            .assertDoesNotExist()
    }

    @Test
    fun declineWonLottery(){
        addWonLottery()
        showScreen()

        composeTestRule
            .onNodeWithTag("Decline Button")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Confirm Action Dialog")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Confirm Button")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithTag("Won Lottery Card")
            .assertDoesNotExist()

        assert(declined.contains("1" to entrant.userID))
    }
}