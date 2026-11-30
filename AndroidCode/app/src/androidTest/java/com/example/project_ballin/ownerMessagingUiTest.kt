package com.example.project_ballin

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.owner.Owner
import com.example.project_ballin.owner.ownerUI.CampsiteListScreen
import org.jetbrains.annotations.TestOnly
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ownerMessagingUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var messagingScreen: MessagingScreen

    private lateinit var message: Message

    val messageList = mutableListOf<Message>()
    val ownerList = mutableListOf<Owner>()
    val entrantList = mutableListOf<Entrant>()

    @Before
    fun setUp(){
        messagingScreen = MessagingScreen()
        message = Message("1", "2", "Good Afternoon", )
        messageList.add(message)
        entrantList.add(Entrant("John", userID = "1"))
        ownerList.add(Owner("Jane", userID = "2"))



    }

    @Test
    fun confirmPastMessage_InputNewMessage_ConfirmNewMessageSeen(){
        composeTestRule.setContent {
            messagingScreen.MessagingScreen(
                navController = rememberNavController(),
                senderID = "1",
                receiverID = "2",
                receiverName = "Jane",
                onAddMessage = {senderID, receiverID, messageContent -> messageList.add(
                    Message(
                        senderID = senderID,
                        recipientID = receiverID,
                        content = messageContent,
                        dateSent = System.currentTimeMillis()
                    ))},
                onGetMessages = {senderID, receiverID -> messageList}
            )
        }

        composeTestRule
            .onNodeWithText("Good Afternoon")
            .assertExists()

        composeTestRule
            .onNodeWithTag("messageContent")
            .assertExists()
            .performTextInput("I")

        composeTestRule
            .onNodeWithTag("sendMessageButton")
            .assertExists()
            .performClick()

        composeTestRule
            .onNodeWithText("I")
            .assertExists()

    }

}