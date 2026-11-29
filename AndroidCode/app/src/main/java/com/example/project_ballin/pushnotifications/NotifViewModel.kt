package com.example.project_ballin.pushnotifications

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.*
import androidx.navigation.compose.*
import com.example.project_ballin.lottery.NotificationBody
import com.example.project_ballin.lottery.SendMessageDto
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create

class NotifViewModel: ViewModel() {

    var state by mutableStateOf(NotifState())
        private set


    private val api: FcmApi = Retrofit.Builder()
        .baseUrl("https://fcm.googleapis.com/fcm")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create()

    fun onRemoveTokenChange(newToken: String) {
        state = state.copy(remoteToken = newToken)
    }
    fun onSubmitRemoteToken() {
        state = state.copy(isEnteringToken = false)
    }

    fun onMessageChange(newMessage: String) {
        state = state.copy(messageText = newMessage)
    }

    fun sendMessage(isBroadcast: Boolean) {
        viewModelScope.launch {
            val messageDto = SendMessageDto(
                to = if (isBroadcast) null else state.remoteToken,
                notification = NotificationBody(
                    title = "New Message", //you won/lost lottery
                    body = state.messageText
                )
            )

            try {
                if (isBroadcast) {
                    api.broadcast(messageDto)
                } else {
                    api.sendMessage(messageDto)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
