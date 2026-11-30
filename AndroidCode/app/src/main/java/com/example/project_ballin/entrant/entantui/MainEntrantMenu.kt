package com.example.project_ballin.entrant.entantui

import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.*
import androidx.navigation.compose.*
import com.example.project_ballin.EntrantList
import com.example.project_ballin.Notification
import com.example.project_ballin.NotificationBuilder
import com.example.project_ballin.reusableui.TopAppBar
import okhttp3.internal.notify

/**
 * The main menu for entrants logging into the app.
 *
 * */

// DO A LOG CAT TO SEE IF adminPrivileges is working
class MainEntrantMenu(){
    /**
     * The entrant menu screen
     * Has the main four items for entrant:
     * - Browse campsites
     * - my reservations
     * - scan QR code
     * - policies and guidelines
     *
     * @param navController the navigation controller for the app
     * @param entrantID the ID of the entrant
     * @param adminPrivileges whether the entrant has admin privileges
     * @param needsNotif whether the entrant gets shown notifications
     */

    @Composable
    fun EntrantMenuScreen(navController: NavController,
                          entrantID: String,
                          adminPrivileges: Boolean = false,
                          needsNotif: Boolean,
                          hasUnseenNotifs: Boolean = false,
                          onGetUnseenNotifs: (String) -> List<Notification>
    ) {

        val entrantList = remember { EntrantList() }
        val entrant = entrantList.getEntrant(entrantID)
        val firstName = entrant?.firstName ?: ""
        val notifBuilder = NotificationBuilder()
        var notifsSent by remember {mutableStateOf(false)}

        if(!notifsSent){
            val unseenNotifs = onGetUnseenNotifs(entrantID)
            var ID = 0
            unseenNotifs.forEach { notif->
                val builder = notifBuilder.BuildNotif("You have a new notification!", notif.content,ID.toString())
                notifBuilder.CreateNotifChannel(
                    context = LocalContext.current,
                    channelID = ID.toString()
                )
                notifBuilder.Notify(ID, LocalContext.current, builder)


            }
            notifsSent = true
        }

        TopAppBar(
            navController,
            screenTitle = "Home",
            backButton = false,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(128.dp))
                Text(
                    text = "Welcome $firstName",
                    fontSize = 34.sp
                )

                Spacer(modifier = Modifier.height(128.dp))
                EntrantHomeButton(
                    "BROWSE CAMPSITES",
                    "Browse Campsites",
                    "BROWSE CAMPSITES",
                    navController,
                    false
                )
                Spacer(modifier = Modifier.height(16.dp))
                EntrantHomeButton(
                    "MY RESERVATIONS",
                    "EntrantBrowseReservations",
                    "MY RESERVATIONS",
                    navController,
                    needsNotif
                )
                Spacer(modifier = Modifier.height(16.dp))
                EntrantHomeButton(
                    "MY CONVERSATIONS",
                    "messageListScreen/$entrantID",
                    "MY CONVERSATIONS",
                    navController,
                    false
                )
                Spacer(modifier = Modifier.height(16.dp))
                EntrantHomeButton(
                    "MY NOTIFICATIONS",
                    "EntrantNotificationListScreen/${entrantID}",
                    "MY NOTIFICATIONS",
                    navController,
                    hasUnseenNotifs
                )
                Spacer(modifier = Modifier.height(16.dp))
                EntrantHomeButton(
                    "SCAN QR CODE",
                    "ScanQRCode/${entrantID}",
                    "SCAN QR CODE", navController,
                    false
                )
                Spacer(modifier = Modifier.height(16.dp))
                EntrantHomeButton(
                    "POLICY AND GUIDELINES",
                    "PoliciesAndGuidelines",
                    "POLICY AND GUIDELINES",
                    navController,
                    false
                )

                if (adminPrivileges) {
                    Spacer(modifier = Modifier.height(16.dp))
                    EntrantHomeButton(
                        "SWITCH MODES",
                        "AdminSwitchModes/$entrantID",
                        "switchModesButton",
                        navController,
                        false
                    )
                }
            }
        }
    }

    /**
     * A button template for the entrant menu screen
     *
     * @param name the name of the button
     * @param destination the destination of the button
     * @param testTag the test tag of the button
     * @param navController the navigation controller for the app
     * @param needsNotif whether the button needs a notification
     */
    @Composable
    fun EntrantHomeButton(
        name: String,
        destination: String,
        testTag: String,
        navController: NavController,
        needsNotif: Boolean
    ) {
        Box{
            Button(
                onClick = {
                    navController.navigate(destination)
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .testTag(testTag) // for UI testing
                    .width(250.dp)
                    .height(85.dp)
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(name)
                }
            }

            if (needsNotif) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Edit",
                    modifier = Modifier.size(70.dp).padding(20.dp).align(Alignment.CenterEnd),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }



    }
}