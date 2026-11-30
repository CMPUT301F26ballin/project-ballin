package com.example.project_ballin.entrant.entantui

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.ui.unit.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.*
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.Campsite
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project_ballin.CampsiteList
import com.example.project_ballin.GeneralDatePicker
import com.example.project_ballin.ui.theme.ProjectBallinTheme
import kotlin.String
import kotlin.collections.sorted

/**
 * The important functions allowing the user to search for campsites based on a variety of factors
 *
 *
 * Sources:
 *  https://www.youtube.com/watch?v=CfL6Dl2_dAE
 *  https://developer.android.com/develop/ui/compose/components/chip
 *  https://dev.to/myougatheaxo/search-bar-in-compose-searchbar-filtering-debounce-554d
 *
 *
 * */
class SearchBar(){


    /**
     * function to clear filters
     * @param modifier the modifier to apply to the filter
     * @param viewModel the view model to use for filtering
     */
    @Composable
    fun ClearFilters(
        modifier: Modifier = Modifier,
        viewModel: SearchViewModel = viewModel()
    ) {

        Button(
            onClick = { viewModel.clearFilters() },
            modifier = modifier.testTag("Clear Filters")
        ){
            Text("Clear Filters")
        }

    }

    /**
     * function to filter campsites by number of guests
     *
     * @param modifier the modifier to apply to the filter
     * @param viewModel the view model to use for filtering
     *
     */
    @Composable
    fun GuestFilter(
        modifier: Modifier = Modifier,
        viewModel: SearchViewModel = viewModel()
    ) {
        val selectedNumOfGuests by viewModel.numOfGuests.collectAsState()

        Text("Max Number of Guests:")
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = modifier
                .fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedNumOfGuests?.toString() ?: "",
                onValueChange = viewModel::onNumOfGuestsChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .width(100.dp)
                    .testTag("Occupancy Filter"),
            )
        }
    }

    /**
     *
     * function to filter campsites by location
     *
     * @param modifier for UI
     * @param viewModel the view model to use for filtering
     * @param getCampsites a lambda function that returns a list of campsites
     *
     */
    @Composable
    fun LocationFilter(
        modifier: Modifier = Modifier,
        viewModel: SearchViewModel = viewModel(),
        getCampsites: () -> List<Campsite>
    ) {
        val locationOptions = getCampsites().map { it.locationName }.distinct()
        val selectedLocation by viewModel.locationFilter.collectAsState()

        Text("Filter by Location:")
        LazyRow(
            modifier = modifier
                .fillMaxWidth()
                .testTag("Location Filter")
        ) {
            items(locationOptions) { location ->
                FilterChip(
                    selected = selectedLocation == location,
                    onClick = {
                        if (selectedLocation == location) {
                            viewModel.onSelectedLocationFilterChange(null)
                        } else {
                            viewModel.onSelectedLocationFilterChange(location)
                        }
                    },
                    label = { Text(location) },
                    modifier = Modifier.testTag("Location Chip: $location")
                )

            }
        }
    }

    /**
     *
     * Function to filter campsites by date
     *
     *@param modifier for UI
     *@param viewModel the view model to use for filtering
     *@param getCampsites a lambda function that returns a list of campsites
     *
     */
    @Composable
    fun DateFilter(
        modifier: Modifier = Modifier,
        viewModel: SearchViewModel,
        getCampsites: () -> List<Campsite>
    ) {

        var showDatePicker by remember { mutableStateOf(false) }

        val campsites = getCampsites()
        val dateOptions = remember(campsites) {
            campsites
                .flatMap { it.availability }
                .distinct()
                .sorted()
        }
        Button(
            onClick = {
                showDatePicker = true
            },
            modifier = modifier.testTag("Date Filter")
        ){
            Text("Filter by Availability")
        }
        if (showDatePicker) {
            GeneralDatePicker().DatePick(
                campAvailableDates = dateOptions,
                onDismiss = { showDatePicker = false },
                onSelect = { viewModel.onSelectedDateFilterChange(it) },
                adding = false
            )
        }

    }

    /**
     *
     * function to display the campsites
     *
     * @param navController the navigation controller to use for navigation,
     * @param modifier the modifier to apply to the filter
     * @param campsite the campsites to display
     * @param entrantID the ID of the entrant
     *
     */
    @Composable
    fun DisplayCampsite(
        navController: NavController,
        modifier: Modifier = Modifier,
        campsite: Campsite,
        entrantID: String
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .clickable {
                    navController.navigate("CampsiteDetailScreen/${campsite.ID}/${entrantID}")

                }
                .testTag("Campsite: ${campsite.name}"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = campsite.name,
                    style = MaterialTheme.typography.headlineMedium
                )

                HorizontalDivider(
                    modifier = Modifier.padding(0.dp, 8.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Location: ${campsite.locationName}",
                )
                Text(
                    text = "Max Number of Guests: ${campsite.occupancy}",
                )
                if (campsite.rating == null){
                    Text(
                        text = "Rating: No Rating",
                    )
                }
                else{
                    Text(
                        text = "Rating: ${campsite.rating}/5",
                    )
                }

            }
        }
    }

    /**
     *
     * searchbar ui element to search for campsites
     *
     * @param navController the navigation controller to use for navigation
     * @param viewModel the view model to use for filtering
     * @param entrantID the ID of the entrant
     * @param getCampsites a lambda function that returns a list of campsites
     *
     */
    @SuppressLint("NotConstructor")
    @Composable
    fun SearchBar(
        navController: NavController,
        viewModel: SearchViewModel = viewModel(),
        entrantID: String,
        getCampsites: () -> List<Campsite>
    ) {
        val queryText by viewModel.query.collectAsState()
        val campsites by viewModel.campsites.collectAsState()

        val allSites = getCampsites().toList()
        LaunchedEffect(allSites) {
            viewModel.updateCampsites(allSites)
        }

        SearchBarContent(
            queryText = queryText,
            onSearchTextChange = viewModel::onSearchTextChange,
            campsites = campsites,
            navController = navController,
            entrantID = entrantID,
            getCampsites = getCampsites,
            viewModel = viewModel
        )
    }


    /**
     * The content of the search bar
     * @param queryText the text in the search bar
     * @param onSearchTextChange a lambda function that takes a string of the text inputted
     * @param campsites the list of campsites to display
     * @param navController the navigation controller to use for navigation
     * @param entrantID the ID of the entrant
     * @param getCampsites a lambda function that returns a list of campsites
     * @param viewModel the view model to use for filtering
     *
     */
    @Composable
    fun SearchBarContent(
        queryText: String,
        onSearchTextChange: (String) -> Unit,
        campsites: List<Campsite>,
        navController: NavController,
        entrantID: String,
        getCampsites: () -> List<Campsite>,
        viewModel: SearchViewModel = viewModel()
    ) {
        var showFilters by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedTextField(
                    value = queryText,
                    onValueChange = onSearchTextChange,
                    modifier = Modifier
                        //.fillMaxWidth()
                        .testTag("Search Bar"),
                    placeholder = { Text("Search Campsites") }
                )

                Button(
                    onClick = { showFilters = !showFilters },
                    modifier = Modifier
                        .testTag("Filters Button")
                        .align(Alignment.CenterVertically),

                ) {
                    Text("Filters")
                }
            }
            if (showFilters) {

                HorizontalDivider(modifier = Modifier.padding(0.dp, 16.dp))

                GuestFilter(viewModel = viewModel)

                Spacer(modifier = Modifier.height(8.dp))

                LocationFilter(viewModel = viewModel, getCampsites = getCampsites)

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DateFilter(viewModel = viewModel, getCampsites = getCampsites)
                    ClearFilters(viewModel = viewModel)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(top = 16.dp))


            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()

            ) {
                items(campsites) { campsite ->

                    Spacer(modifier = Modifier.height(16.dp))

                    DisplayCampsite(
                        navController = navController,
                        campsite = campsite,
                        entrantID = entrantID
                    )
                }
            }
        }
    }
}


