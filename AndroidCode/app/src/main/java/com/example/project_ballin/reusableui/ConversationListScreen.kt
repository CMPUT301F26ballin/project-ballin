package com.example.project_ballin.reusableui

import android.R
import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.project_ballin.Message

/**
 * The screen where a user can see all of their message conversations and click on one to go to.
 *
 * */

class ConversationListScreen {



    /**
     * The composable screen that shows the user a list of their conversations.
     *
     * @param navController The navcontroller of the app
     * @param senderID the ID of the user sending out messages
     * @param conversations A list of the most recent messages in the user's conversations
     * @param onGetUserName A function that gets the name of the other user in the conversation
     *
     * */

    @SuppressLint("NotConstructor")
    @Composable
    fun MessageListScreen(navController: NavController, senderID: String, conversations: List<Message>, onGetUserName:(String)->String){

        TopAppBar(navController, "Your Conversations"){
            Column(modifier = Modifier.padding(16.dp)){
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center){
                    Text("Tap a conversation to continue",
                        style = MaterialTheme.typography.bodyLarge,)
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(conversations){ index, message->
                        val otherUserID: String
                        if(message.senderID == senderID){
                            otherUserID = message.recipientID
                        }
                        else{
                            otherUserID = message.senderID
                        }

                        ConversationItem(
                            message,
                            onGetUserName(otherUserID),
                            onClick = {navController.navigate("messagingScreen/$senderID/$otherUserID")})

                    }
                }
            }
        }

    }

    /**
     * A clickable conversation. When clicked, it brings the user to the conversation
     * they had with the other user
     * @param message the most recent message in that conversation
     * @param otherUserName the name of the user the sender was conversing with
     * @param onClick the function that defines clicked behavior
     *
     * */

    @Composable
    fun ConversationItem(message: Message, otherUserName: String, onClick:()->Unit){
        Card(modifier = Modifier.fillMaxWidth().clickable(onClick = {onClick()})){
            Row(
                modifier = Modifier.padding(16.dp)
            ){
                Text(
                    "${otherUserName}:"
                , style = MaterialTheme.typography.titleLarge
                ,modifier = Modifier.alignByBaseline())

                Spacer(modifier = Modifier.width(16.dp))

                Text(message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.DarkGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .alignByBaseline()
                )
            }

        }
    }

}