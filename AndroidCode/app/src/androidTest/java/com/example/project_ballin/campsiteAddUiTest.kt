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
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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

@RunWith(AndroidJUnit4::class)
class campsiteAddUiTest {

    private lateinit var campsiteListScreen: CampsiteListScreen
    private lateinit var campsiteDetailScreen: CampsiteDetailScreen
    private lateinit var campsiteInputScreen: CampsiteInputScreen
    private lateinit var reservationScreen: OwnerReservationScreen
    private lateinit var testSite: Campsite
    private lateinit var siteList: MutableList<Campsite>
    private lateinit var resList: MutableList<Reservation>
    private lateinit var stubNavController: NavHostController
    private lateinit var stubOwnerID: String
    private lateinit var reservationDetailScreen: ReservationDetailScreen
    

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()


    @Before
    fun varSetup(){

        stubOwnerID = "1"
        campsiteListScreen = CampsiteListScreen()
        campsiteInputScreen = CampsiteInputScreen()
        campsiteDetailScreen = CampsiteDetailScreen()
        reservationScreen = OwnerReservationScreen()
        reservationDetailScreen = ReservationDetailScreen()
        testSite = Campsite(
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

        resList = mutableListOf(Reservation(
            "1",
            listOf(System.currentTimeMillis()-(60000*60*24)),
            "1",
            false,
            "1"

        ),
            Reservation(
                "1",
                listOf(System.currentTimeMillis()+(60000*60*24)),
                "1",
                false,
                "2"

            ),
            Reservation(
                "1",
                listOf(System.currentTimeMillis()+(2*60000*60*24)),
                "1",
                true,
                "3"

            ))

        siteList = mutableListOf(testSite)


    }



    @Composable
    fun ComposableSetup(){
        stubNavController = rememberNavController()
        NavHost(navController = stubNavController, startDestination = "CampsiteListScreen/$stubOwnerID"){
            composable(route = "CampsiteListScreen/{ownerID}"){
                val ownerIDString = it.arguments!!.getString("OwnerID")!!

                campsiteListScreen.CampsiteListScreen(
                    navController = stubNavController,
                    ownerID = ownerIDString,
                    getOwnerSites = {siteList}
                )
            }

            composable("CampsiteInputScreen/{CampID}/{OwnerID}") {
                val siteIDString = it.arguments?.getString("CampID")
                var campsite: Campsite?
                if (siteIDString == null || siteIDString == "none") {
                    Log.d("navigation", "no campsite")
                    campsite = null
                } else {
                    campsite = siteList.find { campsite -> campsite.ID == siteIDString }
                }
                val ownerID = it.arguments!!.getString("OwnerID")

                campsiteInputScreen.CampsiteInputScreen(
                    stubNavController, campsite, ownerID!!,
                    addSite = {
                        siteList.add(it)
                    },
                    updateSite = { oldSite, newSite ->
                        siteList.remove(oldSite)
                        siteList.add(newSite)
                    })
            }

            composable("CampsiteDetailScreen/{CampID}/{userID}") {
                val siteIDString = it.arguments!!.getString("CampID")
                val campsite = siteList.find { campsite -> campsite.ID == siteIDString }
                val userID = it.arguments!!.getString("userID")
                campsiteDetailScreen.CampsiteDetailScreen(stubNavController, campsite!!, userID!!, onGetBookedDates = {
                    mutableListOf(System.currentTimeMillis(), System.currentTimeMillis()+(60000*60*24))
                })
            }

            composable("ownerReservationScreen/{CampID}/{Type}/{OwnerID}") {
                val siteIDString = it.arguments!!.getString("CampID")
                val type = it.arguments!!.getString("Type")
                var reserveList = mutableListOf<Reservation>()
                val ownerID = it.arguments!!.getString("OwnerID")

                if (type == "Past") {
                    resList.forEach { res->
                        if(res.dates!!.last() < System.currentTimeMillis() && res.cancelled == false){
                            reserveList.add(res)
                        }
                    }
                } else if (type == "Active") {
                    resList.forEach { res->
                        if(res.dates!!.last() >= System.currentTimeMillis() && res.cancelled == false){
                            reserveList.add(res)
                        }
                    }
                } else if (type == "Cancelled") {
                    resList.forEach { res->
                        if(res.cancelled == true){
                            reserveList.add(res)
                        }
                    }
                }

                reservationScreen.OwnerReservationScreen(
                    stubNavController,
                    reserveList,
                    ownerID!!,
                    true
                )

            }
            composable("reservationDetailScreen/{resID}/{OwnerID}") {
                val resIDString = it.arguments!!.getString("resID")
                val res = resList.find { res-> res.resID == resIDString }
                val ownerID = it.arguments!!.getString("OwnerID")

                reservationDetailScreen.ReservationDetailScreen(
                    stubNavController,
                    res!!,
                    ownerID!!,
                    onCancel = {
                        val oldRes = resList.find { res -> res.resID == resIDString }
                        val newRes = oldRes
                        newRes!!.cancelled = true
                        resList.remove(oldRes)
                        resList.add(newRes)
                    },
                    onGetEntrant = { Entrant (userID = "1")},
                    onGetCampsite = {siteList.find { camp-> camp.ID == it }})
            }
        }
    }

    @Test
    fun addCampsite_inputAllFields_ConfirmCampsiteIsSeen(){

        composeTestRule
            .setContent { ComposableSetup() }

        composeTestRule
            .onNodeWithTag("newCampsiteButton")
            .assertExists()

        composeTestRule
            .onNodeWithTag("newCampsiteButton")
            .performClick()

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
            .onNodeWithTag("addSiteButton")
            .performClick()

        composeTestRule
            .onNodeWithTag("Hello")
            .assertExists()

    }

    @Test
    fun setCampsiteScreenWithCampsite_CheckDetails_UpdateCampsite_ConfirmUpdates(){
        composeTestRule
            .setContent { ComposableSetup() }

        composeTestRule
            .onNodeWithTag("Test1")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Test1")
            .performClick()

        composeTestRule
            .onNodeWithTag("updateCampsite")
            .assertExists()

        composeTestRule
            .onNodeWithTag("updateCampsite")
            .performClick()

        composeTestRule
            .onNodeWithTag("campName")
            .assertExists()

        composeTestRule
            .onNodeWithTag("campName")
            .performTextInput("Test1Update")

        composeTestRule
            .onNodeWithTag("updateSiteButton")
            .performClick()

        composeTestRule
            .onNodeWithTag("campsiteName")
            .assertTextEquals("Test1Update")
    }

    @Test
    fun checkSiteDetails_CheckActivePastAndCancelledReservations(){
        composeTestRule
            .setContent { ComposableSetup() }

        composeTestRule
            .onNodeWithTag("Test1")
            .assertExists()

        composeTestRule
            .onNodeWithTag("Test1")
            .performClick()

        composeTestRule
            .onNodeWithTag("viewActiveReservationsButton")
            .assertExists()

        composeTestRule
            .onNodeWithTag("viewActiveReservationsButton")
            .performClick()

        composeTestRule
            .onNodeWithTag("Reservation1")
            .assertExists()

        composeTestRule
            .onNodeWithTag("back")
            .performClick()

        composeTestRule
            .onNodeWithTag("viewPastReservationsButton")
            .assertExists()
        composeTestRule
            .onNodeWithTag("viewPastReservationsButton")
            .performClick()

        composeTestRule
            .onNodeWithTag("Reservation2")
            .assertExists()

        composeTestRule
            .onNodeWithTag("back")
            .performClick()

        composeTestRule
            .onNodeWithTag("viewCancelledReservationsButton")
            .assertExists()

        composeTestRule
            .onNodeWithTag("viewCancelledReservationsButton")
            .performClick()

        composeTestRule
            .onNodeWithTag("Reservation3")
            .assertExists()
    }

}