package com.example.project_ballin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project_ballin.admin.adminui.AdminViolationChoiceScreen
import com.example.project_ballin.admin.adminui.AdminViolationListScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tests for the admin's reported violations screens
 * (US 03.02.06 campsite owners, US 03.08.01 ratings, US 03.08.02 reviews):
 * choosing a topic, browsing and searching its reports, viewing a report, and removing it.
 * Uses local reports, so no database needed.
 */
@RunWith(AndroidJUnit4::class)
class AdminViolationScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val adminViolationListScreen = AdminViolationListScreen()

    private val reviewReport = Report(
        reason = "Rude language in review", reportSubject = "Review",
        idBeingReported = "review1", ID = "report1"
    )
    private val spamReviewReport = Report(
        reason = "Spam link in review", reportSubject = "Review",
        idBeingReported = "review2", ID = "report4"
    )
    private val ratingReport = Report(
        reason = "Fake one star rating", reportSubject = "Rating",
        idBeingReported = "rating1", ID = "report2"
    )
    private val ownerReport = Report(
        reason = "Duplicate campsite listing", reportSubject = "Campsite Owner",
        idBeingReported = "owner1", ID = "report3"
    )
    private val allReports = listOf(reviewReport, spamReviewReport, ratingReport, ownerReport)

    /**
     * The three violation screens joined together with the same routes as BallinApp,
     * but showing the local reports above instead of ones from the database.
     */
    @Composable
    private fun ViolationScreens() {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "AdminViolationChoice") {
            composable("AdminViolationChoice") {
                AdminViolationChoiceScreen().AdminViolationChoice(navController)
            }
            composable("AdminViolationList/{subject}") { entry ->
                val subject = entry.arguments?.getString("subject") ?: ""
                adminViolationListScreen.AdminViolationList(
                    navController,
                    allReports.filter { it.reportSubject == subject },
                    onDelete = {}
                )
            }
            composable("AdminViolationDetail/{reportID}") { entry ->
                val reportID = entry.arguments?.getString("reportID") ?: ""
                AdminViolationDetailScreen().AdminViolationDetail(
                    navController,
                    allReports.first { it.ID == reportID },
                    onDelete = {}
                )
            }
        }
    }

    // ---------- Choosing a violation topic ----------

    @Test
    fun violationTopics_showsReviewsRatingsAndOwners() {
        composeRule.setContent { ViolationScreens() }

        composeRule.onNodeWithTag("reviewViolationsButton").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("ratingViolationsButton").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("campsiteOwnerViolationsButton").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun reviewsTopic_showsOnlyReviewReports() { // US 03.08.02
        composeRule.setContent { ViolationScreens() }
        composeRule.onNodeWithTag("reviewViolationsButton").performScrollTo().performClick()

        composeRule.onNodeWithTag("checkReport${reviewReport.ID}").assertIsDisplayed()
        composeRule.onNodeWithTag("checkReport${spamReviewReport.ID}").assertIsDisplayed()
        composeRule.onNodeWithTag("checkReport${ratingReport.ID}").assertDoesNotExist()
        composeRule.onNodeWithTag("checkReport${ownerReport.ID}").assertDoesNotExist()
    }

    @Test
    fun ratingsTopic_showsOnlyRatingReports() { // US 03.08.01
        composeRule.setContent { ViolationScreens() }
        composeRule.onNodeWithTag("ratingViolationsButton").performScrollTo().performClick()

        composeRule.onNodeWithTag("checkReport${ratingReport.ID}").assertIsDisplayed()
        composeRule.onNodeWithTag("checkReport${reviewReport.ID}").assertDoesNotExist()
        composeRule.onNodeWithTag("checkReport${ownerReport.ID}").assertDoesNotExist()
    }

    @Test
    fun campsiteOwnersTopic_showsOnlyOwnerReports() { // US 03.02.06
        composeRule.setContent { ViolationScreens() }
        composeRule.onNodeWithTag("campsiteOwnerViolationsButton").performScrollTo().performClick()

        composeRule.onNodeWithTag("checkReport${ownerReport.ID}").assertIsDisplayed()
        composeRule.onNodeWithTag("checkReport${reviewReport.ID}").assertDoesNotExist()
        composeRule.onNodeWithTag("checkReport${ratingReport.ID}").assertDoesNotExist()
    }

    // ---------- Browsing reports ----------

    @Test
    fun reportList_showsSubjectAndReportedID() {
        composeRule.setContent {
            adminViolationListScreen.AdminViolationList(
                rememberNavController(), listOf(reviewReport), onDelete = {}
            )
        }
        composeRule.onNodeWithText("Report Subject: Review").assertIsDisplayed()
        composeRule.onNodeWithText("ID Being Reported: review1").assertIsDisplayed()
    }

    @Test
    fun reportList_emptyShowsMessage() {
        composeRule.setContent {
            adminViolationListScreen.AdminViolationList(
                rememberNavController(), emptyList(), onDelete = {}
            )
        }
        composeRule.onNodeWithText("No reports to browse through").assertIsDisplayed()
    }

    @Test
    fun tappingReport_opensItsDetails() {
        composeRule.setContent { ViolationScreens() }
        composeRule.onNodeWithTag("reviewViolationsButton").performScrollTo().performClick()
        composeRule.onNodeWithTag("checkReport${reviewReport.ID}").performClick()

        composeRule.onNodeWithText("Report Details").assertIsDisplayed()
        composeRule.onNodeWithText(reviewReport.reason).performScrollTo().assertIsDisplayed()
    }

    // ---------- Searching reports ----------

    @Test
    fun reportSearch_checksReportedIDAndReason() {
        with(adminViolationListScreen) {
            assertTrue(reviewReport.matchesSearch("review1")) // ID being reported
            assertTrue(reviewReport.matchesSearch("RUDE"))    // reason, any case
            assertFalse(reviewReport.matchesSearch("spam"))
        }
    }

    @Test
    fun searchReports_showsOnlyMatches() {
        composeRule.setContent {
            adminViolationListScreen.AdminViolationList(
                rememberNavController(), listOf(reviewReport, spamReviewReport), onDelete = {}
            )
        }
        composeRule.onNodeWithTag("adminSearch").performTextInput("spam")

        composeRule.onNodeWithTag("checkReport${spamReviewReport.ID}").assertIsDisplayed()
        composeRule.onNodeWithTag("checkReport${reviewReport.ID}").assertDoesNotExist()
    }

    @Test
    fun searchReports_noMatchShowsMessage() {
        composeRule.setContent {
            adminViolationListScreen.AdminViolationList(
                rememberNavController(), listOf(reviewReport, spamReviewReport), onDelete = {}
            )
        }
        composeRule.onNodeWithTag("adminSearch").performTextInput("zzz")

        composeRule.onNodeWithTag("noSearchResults").assertIsDisplayed()
    }

    // ---------- Removing a report from the list ----------

    @Test
    fun removeReport_confirmRemovesIt() {
        val reports = mutableStateListOf(reviewReport, spamReviewReport)
        composeRule.setContent {
            adminViolationListScreen.AdminViolationList(
                rememberNavController(), reports, onDelete = { reports.remove(it) }
            )
        }
        composeRule.onNodeWithTag("removeReport${reviewReport.ID}").performClick()
        composeRule.onNodeWithTag("confirmDeleteDialog").assertIsDisplayed()
        composeRule.onNodeWithTag("confirmDelete").performClick()

        composeRule.onNodeWithTag("checkReport${reviewReport.ID}").assertDoesNotExist()
        composeRule.onNodeWithTag("checkReport${spamReviewReport.ID}").assertIsDisplayed()
    }

    @Test
    fun removeReport_cancelKeepsIt() {
        val reports = mutableStateListOf(reviewReport, spamReviewReport)
        composeRule.setContent {
            adminViolationListScreen.AdminViolationList(
                rememberNavController(), reports, onDelete = { reports.remove(it) }
            )
        }
        composeRule.onNodeWithTag("removeReport${reviewReport.ID}").performClick()
        composeRule.onNodeWithTag("cancelDelete").performClick()

        composeRule.onNodeWithTag("confirmDeleteDialog").assertDoesNotExist()
        composeRule.onNodeWithTag("checkReport${reviewReport.ID}").assertIsDisplayed()
        assertEquals(2, reports.size)
    }

    // ---------- Report details ----------

    @Test
    fun reportDetails_showsAllInformation() {
        composeRule.setContent {
            AdminViolationDetailScreen().AdminViolationDetail(
                rememberNavController(), ratingReport, onDelete = {}
            )
        }
        // The details page scrolls, so scroll to each line before checking it
        composeRule.onNodeWithText("Fake one star rating").performScrollTo().assertIsDisplayed() // reason
        composeRule.onNodeWithText("Rating").performScrollTo().assertIsDisplayed()               // subject
        composeRule.onNodeWithText("report2").performScrollTo().assertIsDisplayed()              // report ID
        composeRule.onNodeWithText("rating1").performScrollTo().assertIsDisplayed()              // ID being reported
    }

    @Test
    fun reportDetails_removeAfterConfirm() {
        var deleted: Report? = null
        composeRule.setContent {
            AdminViolationDetailScreen().AdminViolationDetail(
                rememberNavController(), ratingReport, onDelete = { deleted = it }
            )
        }
        composeRule.onNodeWithTag("removeReport").performScrollTo().performClick()
        composeRule.onNodeWithTag("confirmDelete").performClick()

        assertEquals(ratingReport, deleted)
    }

    @Test
    fun reportDetails_cancelKeepsReport() {
        var deleted: Report? = null
        composeRule.setContent {
            AdminViolationDetailScreen().AdminViolationDetail(
                rememberNavController(), ratingReport, onDelete = { deleted = it }
            )
        }
        composeRule.onNodeWithTag("removeReport").performScrollTo().performClick()
        composeRule.onNodeWithTag("cancelDelete").performClick()

        composeRule.onNodeWithTag("confirmDeleteDialog").assertDoesNotExist()
        assertNull(deleted)
    }
}
