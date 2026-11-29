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
import com.example.project_ballin.lottery.Lottery
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EntrantReservationsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val day = 24L * 60 * 60 * 1000
    private val now = System.currentTimeMillis()
    private val campsites = mutableListOf<Campsite>()
    private val currentReservations = mutableListOf<Reservation>()
    private val activeLotteries = mutableListOf<Lottery>()

    private lateinit var entrant: Entrant
    private lateinit var campsite: Campsite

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
        campsites.add(campsite)
    }

    private fun showScreen() {
        composeTestRule.setContent {
            ActiveReservationScreen().ActiveReservations(
                rememberNavController(),
                entrant = entrant,
                getCampsite = { campsiteID -> campsites.find { it.ID == campsiteID } },
                getCurrentReservations = { currentReservations.toList() },
                getActiveLotteries = { activeLotteries.toList() },
                onLeaveLottery = { lottery, e ->
                    lottery.waitList.remove(e.userID)
                    activeLotteries.remove(lottery)
                },
                onLeaveReservation = { currentReservations.remove(it) }
            )
        }
    }

    private fun addReservation() {
        currentReservations.add(
            Reservation(campsite.ID, listOf(now + 10 * day, now + 12 * day), entrant.userID, false, "1")
        )
    }

    private fun addLottery() {
        val lottery = Lottery(
            lotteryID = "1",
            lotteryOwnerID = "1",
            numWinners = 1,
            associatedSites = mutableListOf(campsite.ID),
            registrationStart = now + 10 * day,
            registrationEnd = now + 12 * day,
        )
        lottery.waitList.add(entrant.userID)
        activeLotteries.add(lottery)
    }

    //Current reservations are shown on screen
    @Test
    fun reservationIsShown() {
        addReservation()
        showScreen()

        composeTestRule
            .onNodeWithTag("Current Reservation Card")
            .assertExists()

        composeTestRule
            .onNodeWithText("Waterton Campground 1", substring = true)
            .assertExists()
    }

    //Can cancel a reservation
    @Test
    fun cancellingReservationRemovesCard() {
        addReservation()
        showScreen()

        composeTestRule
            .onNodeWithTag("Cancel Reservation Button")
            .performClick()

        composeTestRule
            .onNodeWithTag("Confirm Action Dialog")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Confirm Button")
            .performClick()

        composeTestRule
            .onNodeWithTag("Confirm Action Dialog")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithTag("Current Reservation Card")
            .assertDoesNotExist()
    }

    @Test
    fun lotteryIsShown(){
        addLottery()
        showScreen()

        composeTestRule
            .onNodeWithTag("Active Lottery Card")
            .assertExists()
    }

    //Can leave a lottery
    @Test
    fun leavingLotteryRemovesCard() {
        addLottery()
        showScreen()

        composeTestRule
            .onNodeWithTag("Leave Waiting List Button")
            .performClick()

        composeTestRule
            .onNodeWithTag("Confirm Button")
            .performClick()

        composeTestRule
            .onNodeWithTag("Active Lottery Card")
            .assertDoesNotExist()
    }
}