package com.example.project_ballin.owner.ownerUI

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import com.example.project_ballin.lottery.Lottery
import com.example.project_ballin.reusableui.TopAppBar

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.project_ballin.Campsite
import com.example.project_ballin.lottery.LotteryList

class LotteryListScreen() {
    /**
     * The screen to view all of the owners lotteries
     * and the add lottery button.
     *
     * @param navController the navController of the app
     * @param ownerID the ID of the owner user accessing the list
     * @param ownerLotteries the lotteries created by the owner
     * @param groupLotteries openly acessable group lotteries
     * @param enrolledGroupLotteries the group lotteries this owner belongs to
     * @param getCampsite the function to get a campsite by ID
     * */
    @SuppressLint("NotConstructor")
    @Composable
    fun LotteryListScreen(
        navController: NavController,
        ownerID: String,
        ownerLotteries: List<Lottery>,
        groupLotteries: List<Lottery>,
        enrolledGroupLotteries: List<Lottery>,
        getCampsite: (String) -> Campsite?,
    ) {
        val lotteries = ownerLotteries
        TopAppBar(navController, "My Lotteries") {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    item() {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            NewLotteryButton(navController, ownerID)
                        }
                    }
                    if (lotteries.isEmpty()) {
                        item() {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No active lotteries",
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    item() {
                            Text("My Lotteries",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold)
                        // owners own primary owner lotteries
                        LotteryListView(navController, ownerID, lotteries, getCampsite)
                        Spacer(Modifier.height(16.dp))
                    }

                    item(){
                        Text("Enrolled Group Lotteries",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                        // group lotteries not owned by owner that they have contributed campsites to
                        LotteryListView(navController, ownerID, enrolledGroupLotteries, getCampsite)
                        Spacer(Modifier.height(16.dp))
                    }

                    item(){
                            Text("Public Group Lotteries",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                        // group lotteries not enrolled in, open to contribute to
                        LotteryListView(navController, ownerID, groupLotteries, getCampsite)
                        Spacer(Modifier.height(16.dp))
                    }
            }
        }
    }

    /**
     * Holds the list of lotteries
     * @param navController the navController of the app
     * @param ownerID the ID of the owner user accessing the list
     * @param lotteries the list of lotteries to display for this owner
     * @param getCampsite the function to get a campsite by ID
     */
    @Composable
    fun LotteryListView(
        navController: NavController,
        ownerID: String,
        lotteries: List<Lottery>,
        getCampsite: (String) -> Campsite?
    ) {
        if (lotteries.isEmpty()) {
            Text("No active lotteries")
        } else {
            lotteries.forEach { lottery ->
                Spacer(Modifier.height(16.dp))
                LotteryItem(
                    lottery,
                    onClick = { navController.navigate("LotteryDetailScreen/$ownerID?LotteryID=${lottery.lotteryID}") },
                    getCampsite = getCampsite
                )
            }
        }
    }

    /**
     * Create new lottery button
     *
     * @param navController the navController of the app
     * @param ownerID the ID of the owner user accessing the list
     */
    @Composable
    fun NewLotteryButton(
        navController: NavController,
        ownerID: String
    ) {
        Button(
            modifier = Modifier
                .testTag("newLotteryButton"),
            onClick = { navController.navigate("LotteryDetailScreen/$ownerID") })
        {
            Text("Create new lottery")
        }
    }

    /**
     * A single row of the lottery list
     *
     * @param lottery the lottery of the entry,
     * @param onClick what to do when clicked
     * @param getCampsite the function to get a campsite by ID
     * */

    @Composable
    fun LotteryItem(
        lottery: Lottery,
        onClick: () -> Unit,
        getCampsite: (String) -> Campsite?
    ) {
        Card(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("campsiteSelectable_${lottery.lotteryID}"),
            colors = if(!lottery.bWinnersDrawn) {
                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            } else {
                CardDefaults.cardColors()
            },
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Row {
                    if (lottery.bWinnersDrawn) {
                        Text("Lottery has completed", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                Row {
                    if (lottery.multipleOwnerLottery) {
                        Text("Group Lottery", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
                Row {
                    Text("Lottery period: ", fontWeight = FontWeight.Bold)
                    Text("${formatDateMillisToDMY(lottery.registrationStart!!)} " +
                                "to ${formatDateMillisToDMY(lottery.registrationEnd!!)}")
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Row {
                    Text("Booking period: ", fontWeight = FontWeight.Bold)
                    Text("${formatDateMillisToDMY(lottery.bookingStart!!)} " +
                                "to ${formatDateMillisToDMY(lottery.bookingEnd!!)}")
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Column {
                    // list of the sites
                    Text("Lottery Campsites", fontWeight = FontWeight.Bold)
                    if (lottery.associatedSites.isEmpty()) Text("No sites associated")
                    lottery.associatedSites.forEach { id ->
                        val campsite = getCampsite(id)
                        if (campsite != null) {
                            Row() {
                                Text("${campsite.name} - ${campsite.description}")
                            }
                        }
                    }
                }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

    /**
     * Convert the date picker Long millis times to standard date format
     *
     * @param millis the millis to convert
     * @return the formatted date (dd/mm/yyyy)
     */
    fun formatDateMillisToDMY(millis: Long): String {
        val format = java.text.SimpleDateFormat("dd/MM/yyyy")
        format.timeZone = java.util.TimeZone.getTimeZone("UTC")
        return format.format(java.util.Date(millis))
    }
}