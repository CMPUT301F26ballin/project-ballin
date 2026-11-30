package com.example.project_ballin

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.entrant.entantui.EntrantLeaveCampsiteReview
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EntrantReviewsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val day = 24L * 60 * 60 * 1000
    private val now = System.currentTimeMillis()
    private val campsites = mutableListOf<Campsite>()
    private val pastReservations = mutableListOf<Reservation>()
    private val cancelledReservations = mutableListOf<Reservation>()
    private val reviews = mutableListOf<Review>()
    private val ratings = mutableListOf<Rating>()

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
            mutableListOf("One", "1"),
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
            EntrantLeaveCampsiteReview().EntrantGiveCampsiteReviewScreen(
                rememberNavController(),
                entrant = entrant,
                campsiteID = campsite1.ID,
                getReview = {
                    reviews.find { it.campsiteID == campsite1.ID }
                },
                getRating = {
                    ratings.find { it.campsiteID == campsite1.ID }
                },
                getCampsiteRatings = {
                    ratings.filter { it.campsiteID == campsite1.ID }
                },
                onAddRating = {
                    ratings.add(it)
                },
                onAddReview = {
                    reviews.add(it)
                },
                onUpdateRating = {
                    campsiteID, rating -> campsite1.rating = rating
                }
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



    @Test
    fun ableToLeaveAReview() {
        showScreen()

        composeTestRule
            .onNodeWithTag("Rating Star 4")
            .performClick()

        composeTestRule
            .onNodeWithTag("Review Input")
            .performTextInput("Stinky")

        composeTestRule
            .onNodeWithTag("Submit Review")
            .assertIsEnabled().performClick()

        composeTestRule
            .onNodeWithTag("Confirm Action Dialog")
            .assertExists()

        composeTestRule.onNodeWithTag("Confirm Button").performClick()



        assertEquals(1, ratings.size)
        assertEquals(4, ratings[0].ratingNumber)
        assertEquals(1, reviews.size)
        assertEquals("Stinky", reviews[0].content)
    }

    @Test
    fun pastReviewIsShownWhenAlreadyReviewed() {

        ratings.add(Rating(entrant.userID, 4, campsite1.ID))
        reviews.add(Review(entrant.userID, "Stinky", campsite1.ID))
        showScreen()

        composeTestRule
            .onNodeWithTag("Past Review Card")
            .assertExists()
        composeTestRule
            .onNodeWithTag("Review Input")
            .assertDoesNotExist()
    }
}