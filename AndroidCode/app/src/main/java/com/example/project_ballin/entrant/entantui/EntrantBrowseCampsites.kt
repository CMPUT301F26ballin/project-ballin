package com.example.project_ballin.entrant.entantui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.*
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.Campsite
import com.example.project_ballin.CampsiteList
import com.example.project_ballin.reusableui.TopAppBar

/**
 *The screen allowing the entrant to browse campsites based on a variety of factors
 *
 *
 * */
class EntrantBrowseCampsites(){
    /**
     * The entrant browse campsites page
     * Entrants can search for campsites by name, location, and number of occupants (so far)
     *
     * @param navController the navigation controller for the app
     * @param getCampsites a lambda function that returns a list of campsites
     * @param entrantID the ID of the entrant
     *
     */
    @SuppressLint("NotConstructor")
    @Composable
    fun EntrantBrowseCampsites(
        navController: NavController,
        getCampsites: () -> List<Campsite>,
        entrantID: String
    ) {
        TopAppBar(
            navController,
            "Browse Campsites"
        ) {
            val searchBar = SearchBar()
            Spacer(modifier = Modifier.height(16.dp))
            searchBar.SearchBar(navController, getCampsites = getCampsites, entrantID = entrantID)
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun EntrantBrowseCampsitesPreview() {
        val navController = rememberNavController()
        val campsiteList = CampsiteList()
        EntrantBrowseCampsites(navController, getCampsites = { emptyList() }, "123")
    }
}