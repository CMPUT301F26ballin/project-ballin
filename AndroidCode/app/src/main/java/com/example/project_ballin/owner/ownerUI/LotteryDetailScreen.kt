package com.example.project_ballin.owner.ownerUI

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.project_ballin.lottery.Lottery
import com.example.project_ballin.reusableui.TopAppBar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.project_ballin.Campsite
import com.example.project_ballin.entrant.entantui.DateRangePicker
import kotlin.uuid.Uuid

class LotteryDetailScreen() {
    /**
     * the screen to create or update a lotterys details.
     * Edits a lottery if passed one,
     * otherwise allows entering details of a new lottery to create
     *
     * @param navController the navController of the app
     * @param lottery the Lottery to edit, or null if creating a new one
     * @param ownerID the ID of the owner of the lottery
     * @param ownerSites the list of campsites owned by the owner
     * @param getCampsite the function to get a campsite by ID
     * @param addLottery the function to add a new lottery
     * @param updateLottery the function to update an existing lottery
     * @param drawLottery the function to draw for a lottery and mark it completed
     */
    @SuppressLint("NotConstructor")
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun LotteryDetailScreen(
        navController: NavController,
        lottery: Lottery?, // null if creating a new lottery
        ownerID: String,
        ownerSites: List<Campsite>,
        getCampsite: (String) -> Campsite?,
        addLottery: (Lottery) -> Unit,
        updateLottery: (oldLottery: Lottery, newLottery: Lottery) -> Unit,
        drawLottery: (Lottery) -> Unit = {}
    ) {
        val registrationDateState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = lottery?.registrationStart,
            initialSelectedEndDateMillis = lottery?.registrationEnd
        )
        val bookingDateState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = lottery?.bookingStart,
            initialSelectedEndDateMillis = lottery?.bookingEnd
        )
        var occupancy by remember { mutableStateOf(lottery?.occupancy?.toString() ?: "") }
        var numWinners by remember { mutableStateOf(lottery?.numWinners?.toString() ?: "") }
        var selectedSiteIDs by remember { mutableStateOf(lottery?.associatedSites ?: listOf()) }
        var groupLottery by remember { mutableStateOf(lottery?.multipleOwnerLottery ?: false) }

        var drawLotteryClicks by remember {mutableStateOf(0)}

        val isNew = lottery == null
        // need to know if we are the primary owner of this lottery so we have full edit permission
        val isPrimaryOwner = isNew || lottery.lotteryOwnerID == ownerID
        // can add sites if we are the primary owner, or if it's a group lottery
        val canAddSites = isPrimaryOwner || (lottery?.multipleOwnerLottery == true)
        val contributedToLottery = lottery?.additionalLotteryOwners?.contains(ownerID)

        TopAppBar(
            navController,
            if (isNew) "New Lottery Details" else "Edit Lottery Details"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        modifier = Modifier.testTag("drawLotteryNowButton"),
                        onClick = {
                            if (lottery != null && isPrimaryOwner && !lottery.bWinnersDrawn) {
                                drawLotteryClicks++
                                if (drawLotteryClicks >= 3) {
                                    drawLottery(lottery!!)
                                    drawLotteryClicks = 0
                                }
                            }
                        },
                        enabled = lottery != null && isPrimaryOwner && !lottery.bWinnersDrawn
                    ) {
                        Text(
                            if (drawLotteryClicks == 0) { "Draw lottery early" }
                            else { "Tap ${3 - drawLotteryClicks} more times to confirm" }
                        )
                    }

                    Button(
                        modifier = Modifier.testTag("confirmLotteryButton"),
                        enabled = lottery?.bWinnersDrawn != true,
                        onClick = {
                            // confirms the lottery details are valid
                            // and either creates a new lottery or updates an existing one
                            val mySiteIDs = ownerSites.map { it.ID }.toList()
                            if(lottery != null && !isPrimaryOwner && canAddSites) {
                                // only edit this secondary users sites
                                val mySites = selectedSiteIDs.filter { it in mySiteIDs }
                                val otherSites = lottery.associatedSites.filter {it !in mySiteIDs}
                                val owners = lottery.additionalLotteryOwners.toMutableList()
                                if (mySites.isNotEmpty() && ownerID !in owners) owners.add(ownerID)
                                if (mySites.isEmpty()) owners.remove(ownerID)

                                updateLottery(
                                    lottery,
                                    lottery.copy(
                                        associatedSites = (otherSites + mySites).toMutableList(),
                                        additionalLotteryOwners = owners
                                    )
                                )
                                navController.popBackStack()
                                return@Button
                            }

                            val regStart = registrationDateState.selectedStartDateMillis
                            val regEnd = registrationDateState.selectedEndDateMillis
                            val bookStart = bookingDateState.selectedStartDateMillis
                            val bookEnd = bookingDateState.selectedEndDateMillis
                            val occ = occupancy.toIntOrNull()
                            val winners = numWinners.toIntOrNull()
                            val sites = selectedSiteIDs

                            if (
                                regStart == null ||
                                regEnd == null ||
                                bookStart == null ||
                                bookEnd == null ||
                                (occ != null && occ <= 0) ||
                                winners == null ||
                                winners <= 0 ||
                                sites.isEmpty() ||
                                regEnd < regStart ||
                                bookEnd < bookStart ||
                                bookStart < regEnd // registration still active while booking started
                            ) {
                                return@Button
                                // invalid lottery details
                            }

                        // start with the existing lottery or make a new one
                        val baseLottery = lottery ?: Lottery(
                            lotteryID = Uuid.random().toString(),
                            lotteryOwnerID = ownerID
                        )
                            val keptOthers = if (groupLottery) baseLottery.associatedSites.filter { it !in mySiteIDs } else emptyList()
                        val newLottery = baseLottery.copy(
                            registrationStart = regStart,
                            registrationEnd = regEnd,
                            bookingStart = bookStart,
                            bookingEnd = bookEnd,
                            occupancy = occ,
                            numWinners = winners,
                            multipleOwnerLottery = groupLottery,
                            associatedSites = (keptOthers + sites.filter {it in mySiteIDs}).toMutableList(),
                            additionalLotteryOwners = if (groupLottery) baseLottery.additionalLotteryOwners else mutableListOf()
                        )
                        if (lottery == null) {
                            addLottery(newLottery)
                        } else {
                            updateLottery(lottery, newLottery)
                        }
                        navController.popBackStack()
                            return@Button
                    }) {
                        Text("Save Lottery")
                    }

                }

                Spacer(modifier = Modifier.height(16.dp))
                DateRangeSelectionButton("Registration Dates", registrationDateState, enabled = isPrimaryOwner)
                Spacer(modifier = Modifier.height(16.dp))
                DateRangeSelectionButton("Booking Dates", bookingDateState, enabled = isPrimaryOwner)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(modifier = Modifier.weight(1f)){
                        OutlinedTextField(
                            value = numWinners,
                            onValueChange = { numWinners = it },
                            label = { Text("Lottery winners") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("WinnerCountEntry"),
                            enabled = isPrimaryOwner,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)){
                        OutlinedTextField(
                            value = occupancy,
                            onValueChange = { occupancy = it },
                            label = { Text("Waitlist limit (optional)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("WaitlistLimitEntry"),
                            enabled = isPrimaryOwner,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)){
                        Text("Group lottery? Other owners can add their campsites, only you can edit the lottery details")

                    }
                    Column(){
                        Switch(
                            checked = groupLottery,
                            onCheckedChange = { groupLottery = it },
                            enabled = isPrimaryOwner
                        )
                    }

                }

                Spacer(modifier = Modifier.height(16.dp))

                if (lottery != null) {
                    Spacer(modifier = Modifier.width(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            modifier =
                                Modifier.testTag("viewEntrantsButton"),
                            onClick = {
                                navController.navigate(
                                    "WaitlistListScreen/${lottery.lotteryID}"
                                ) },
                            enabled = (contributedToLottery == true) || isPrimaryOwner
                        ) {
                            Text("View waitlist")
                        }

                        Button(
                            modifier =
                                Modifier.testTag("sendNotificationButton"),
                            onClick = {
                                navController.navigate(
                                    "NotificationSendScreen/$ownerID/${lottery.lotteryID}"
                                ) },
                            enabled = (contributedToLottery == true) || isPrimaryOwner
                        ) {
                            Text("Notify Entrants")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .border(1.dp, Color.Gray)
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text("Selected Campsites")
                        if (selectedSiteIDs.isEmpty()) Text("No sites selected")
                        selectedSiteIDs.forEach { id ->
                            val campsite = getCampsite(id)
                            if (campsite != null) Text("${campsite.name} - ${campsite.description}")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text("Campsites")

                if (ownerSites.isEmpty()) Text("You don't have any campsites")
                else {
                    ownerSites.forEach {
                        val isSelected = selectedSiteIDs.contains(it.ID)

                        CampsiteSelectable(
                            campsite = it, isSelected = isSelected,
                            onClick = {
                                selectedSiteIDs = if (isSelected) selectedSiteIDs - it.ID
                                else selectedSiteIDs + it.ID
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    /**
     * A single row of the campsite list, click to select it
     *
     * @param campsite the campsite of the entry
     * @param isSelected whether the campsite is selected
     * @param onClick what to do when clicked
     */
    @Composable
    fun CampsiteSelectable(
        campsite: Campsite,
        isSelected: Boolean,
        onClick: () -> Unit
    ) {
        val image = remember(campsite.images) {
            campsite.images.firstOrNull()?.let {
                val bytes = it.toBytes()
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }
        }
        Card(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("campsiteSelectable_${campsite.ID}"),
            colors = if(isSelected) {
                CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            } else {
                CardDefaults.cardColors()
            },
            border = if (isSelected) {
                BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            } else {
                null
            }
        ) {
            Row (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ){
                Column(
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Text(campsite.locationName)
                    Text(campsite.name)
                    Text(campsite.description)
                }

                if (image != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Image(
                        bitmap = image,
                        contentDescription = "site image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }

        }
    }


    /**
     * A date range selection button
     *
     * @param label the label of the button
     * @param state the state of the date range picker
     *
     * Sources used:
     * https://developer.android.com/reference/kotlin/androidx/compose/material3/DatePickerDialog.composable
     */
    @Composable
    fun DateRangeSelectionButton(
        label: String,
        state: DateRangePickerState,
        enabled: Boolean = true) {
        var showPicker by remember { mutableStateOf(false) }

        val start = state.selectedStartDateMillis
        val end = state.selectedEndDateMillis
        val text = if (start != null && end != null) "${formatDateMillisToDMY(start)} to ${
            formatDateMillisToDMY(end)
        }"
        else "Dates not set"

        Text(label)

        Button(
            onClick = { showPicker = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled) {
            Text(text)
        }

        if (showPicker) {
            DatePickerDialog(
                onDismissRequest = { showPicker = false },
                confirmButton = {
                    Button(onClick = { showPicker = false }) {
                        Text("Confirm")
                    }
                },
                dismissButton = {
                    Button(onClick = {
                        showPicker = false
                        state.setSelection(null, null)
                    }) {
                        Text("Cancel")
                    }
                }
            ) {
                DateRangePicker(
                    state = state,
                    showModeToggle = false,
                    modifier = Modifier.height(500.dp)
                )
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