package com.example.project_ballin

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.testing.TestNavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.owner.ownerUI.CampsiteInputScreen
import com.example.project_ballin.owner.ownerUI.CampsiteListScreen
import com.example.project_ballin.owner.ownerUI.OwnerReservationScreen
import com.example.project_ballin.ui.theme.ProjectBallinTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.lang.Thread.sleep

@RunWith(AndroidJUnit4::class)
class campsiteAddUiTest {


    

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var campsiteListScreen: CampsiteListScreen
    private lateinit var campsiteDetailScreen: CampsiteDetailScreen
    private lateinit var campsiteInputScreen: CampsiteInputScreen
    private lateinit var testSite1: Campsite
    private lateinit var testSite2: Campsite
    private var siteList: MutableList<Campsite> = mutableListOf<Campsite>()
    private lateinit var stubOwnerID: String

    @Before
    fun varSetup(){

        stubOwnerID = "1"
        campsiteListScreen = CampsiteListScreen()
        campsiteInputScreen = CampsiteInputScreen()
        campsiteDetailScreen = CampsiteDetailScreen()
        testSite1 = Campsite(
            name = "Test1",
            ID = "1",
            lat = 1.0,
            lon = 1.0,
            locationName = "nowhere",
            tags = mutableListOf("Tents"),
            price = 1f,
            rating = 5f,
            rules = "none",
            description = "none",
            occupancy = 2,
            images = mutableListOf(),
            ownerID = "1",
            availability = mutableListOf(12345),
        )

        testSite2 = Campsite(
            name = "Test2",
            ID = "2",
            lat = 1.0,
            lon = 1.0,
            locationName = "nowhere",
            tags = mutableListOf("Tents"),
            price = 1f,
            rating = 5f,
            rules = "none",
            description = "none",
            occupancy = 2,
            images = mutableListOf(),
            ownerID = "1",
            availability = mutableListOf(12345),
        )


        siteList.add(testSite1)
        siteList.add(testSite2)

    }





    @Test
    fun createNewCampsite_ConfirmCampsiteIsCreated(){

        composeTestRule
            .setContent { campsiteInputScreen.CampsiteInputScreen(
                navController = rememberNavController(),
                oldSite = null,
                addSite = {siteList.add(it)},
                updateSite = {oldSite, newSite -> },
                ownerID = "1"
            ) }

        composeTestRule
            .onNodeWithTag("campName")
            .assertExists()

        composeTestRule
            .onNodeWithTag("campName")
            .performTextInput("Hello")

        composeTestRule
            .onNodeWithTag("campPrice")
            .performTextInput("65")

        composeTestRule
            .onNodeWithTag("campRules")
            .performTextInput("Have Fun!")

        composeTestRule
            .onNodeWithTag("campDesc")
            .performTextInput("The best campsite ever!")

        composeTestRule
            .onNodeWithTag("tagInput")
            .performTextInput("Tents")

        composeTestRule
            .onNodeWithTag("addTag")
            .performClick()

        composeTestRule
            .onNodeWithTag("removeTag")
            .assertExists()

        composeTestRule
            .onNodeWithTag("removeTag")
            .performClick()

        composeTestRule
            .onNodeWithTag("removeTag")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithTag("tagInput")
            .performTextInput("Tents")

        composeTestRule
            .onNodeWithTag("addTag")
            .performClick()

        composeTestRule
            .onNodeWithTag("campOccupancy")
            .performTextInput("15")

        composeTestRule
            .onNodeWithTag("campLocName")
            .performTextInput("Waterton")

        composeTestRule
            .onNodeWithTag("googleMap")
            .performClick()

        sleep(3000)

        composeTestRule
            .onNodeWithTag("addDateButton")
            .performClick()

        composeTestRule
            .onNodeWithText("Wednesday, November 11, 2026")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithText("Thursday, November 12, 2026")
            .assertExists()
            .performClick()

        sleep(3000)

        composeTestRule
            .onNodeWithTag("confirmDatePick")
            .assertExists()
            .performClick()

        sleep(3000)

        composeTestRule
            .onNodeWithTag("addSiteButton")
            .performClick()

        sleep(3000)

        Log.d("Site", "${siteList.size}")
        val site = siteList.find { site-> site.name == "Hello" }

        assert(site != null)


    }

    @Test
    fun updateCampsite_confirmUpdates(){

        val oldSite = siteList.first()

        composeTestRule
            .setContent {
                campsiteInputScreen.CampsiteInputScreen(
                    navController = rememberNavController(),
                    oldSite = oldSite,
                    addSite = {},
                    updateSite = {oldSite, newSite ->
                        siteList.remove(oldSite)
                        siteList.add(newSite)
                        Log.d("sites", "Updating Site")
                    },
                    ownerID = "1"
                )
        }

        composeTestRule
            .onNodeWithTag("campName")
            .assertExists()

        composeTestRule
            .onNodeWithTag("campName")
            .performTextInput("Update")

        composeTestRule
            .onNodeWithTag("updateSiteButton")
            .assertExists()
            .performClick()

        sleep(10000)

        siteList.forEach { site-> Log.d("site", site.name) }

        val find = siteList.find { site-> site.name == "UpdateTest1" }
        assert(find != null)
    }

}