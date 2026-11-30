package com.example.project_ballin

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.project_ballin.reusableui.TopAppBar
import java.text.DateFormat
import java.util.Date
import java.util.Locale


class MessageListScreen {
    val adminSearch = AdminSearch()
    val confirmDeleteDialog = ConfirmDeleteDialog()

    /**
     * Searches a message by its content, sender, receiver, and date sent.
     *
     * @param query the search text
     * @return true if the message matches the search
     */
    fun Message.matchesSearch(query: String): Boolean =
        adminSearch.matchesQuery(query, content, senderID, recipientID, dateSent.toString(), getFormattedDate())
// LEIGHAN ADDED getFormattedDate()
    /**
     * A composable that shows the overview of all the messages
     * sent by an owner to an entrant.
     *
     * @param navController the navController of the app
     * @param navController the navController of the app
     * @param messages the list of messages to iterate through
     */
    @Composable
    fun MessageList(
        navController: NavController,
        messages: List<Message>,
        onDelete: (Message) -> Unit
    ) {

        TopAppBar(
            navController = navController,
            screenTitle = "Messages",
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(34.dp))

                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No messages to browse through")
                    }
                } else {
                    // What the admin typed in the search box (kept when the screen rotates)
                    var query by rememberSaveable { mutableStateOf("") }
                    val results = messages.filter { it.matchesSearch(query) }

                        adminSearch.AdminSearchField(
                        query,
                        onQueryChange = { query = it },
                        placeholder = "Search messages"
                    )

                    if (results.isEmpty()) {
                        Text(
                            "No messages match \"${query.trim()}\".",
                            modifier = Modifier.padding(16.dp).testTag("noSearchResults")
                        )
                    } else {
                        ListMessages(navController, results, onDelete = {onDelete(it)})
                    }
                }
            }
        }
    }

    /**
     * Shows all the messages in a list.
     *
     * @param navController the navController of the app
     * @param messages the list of messages to iterate through
     * @param onDelete runs when the delete button is pressed
     */
    @Composable
    fun ListMessages(navController: NavController, messages: List<Message>, onDelete: (Message) -> Unit) {
        var messageToDelete by remember { mutableStateOf<Message?>(null) }
        // Load the user lists once for this screen. Making new ones every time the
        // screen redrew made it redraw forever, which froze the UI tests (timeouts).
        val entrantList = remember { EntrantList() }
        val ownerList = remember { OwnerList() }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(messages) { index, message ->
                MessageButtonRow(index, message, navController, onDelete = { messageToDelete = message },
                    entrantList = entrantList, ownerList = ownerList)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        messageToDelete?.let { message ->
            confirmDeleteDialog.ConfirmDeleteDialog(
                itemDescription = "the message",
                onConfirm = {
                    onDelete(message)
                    messageToDelete = null
                },
                onCancel = { messageToDelete = null }
            )
        }
    }

    /**
     * Shows the general overview of a specific message,
     * it'll be a clickable button, showing ID and date sent only.
     *
     * @param index the index of the message in the list
     * @param message the message to show
     * @param navController the navController of the app
     * @param onDelete runs when the delete button is pressed
     * @param entrantList the entrants, to look up the sender's name
     * @param ownerList the owners, to look up the sender's name
     */
    @Composable
    fun MessageButtonRow(
        index: Int,
        message: Message,
        navController: NavController,
        onDelete: (Message) -> Unit,
        entrantList: EntrantList,
        ownerList: OwnerList
    ) {
        Card(
            onClick = {
                navController.navigate("AdminMessageDetails/${message.ID}")
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .testTag("checkMessage${message.ID}") // for UI testing
                .fillMaxWidth(),
            colors = CardDefaults.cardColors()
        ) {

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Message ${index + 1}",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    val entrant = entrantList.getEntrant(message.senderID)
                    val owner = ownerList.getOwner(message.senderID)

                    // Trying to get name because its more useful information
                    // at a glance for admin, rather than UUID unique ID- harder to decipher
                    val senderUserName =
                        when {
                            entrant != null ->
                                "${entrant.firstName} ${entrant.lastName}"
                            owner != null ->
                                "${owner.firstName} ${owner.lastName}"
                            else ->
                                "Anonymous User"
                        }
                    Text("Date Sent: ${message.getFormattedDate()}")
                    Text("Sender: $senderUserName")
                }

                Button(
                    onClick = { onDelete(message) },
                    modifier = Modifier
                        .testTag("removeMessage_${message.ID}"), // for UI testing
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Remove")
                }
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun MessageListScreenPreview() {
        val navController = rememberNavController()

        val sampleMessages = listOf(
            Message("1", "1", "Hello", System.currentTimeMillis(), "1"),
            Message("2", "2", "Hi", System.currentTimeMillis(), "2")
        )
        MessageList(navController, sampleMessages, onDelete = {})
    }
}
