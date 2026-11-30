package com.example.project_ballin.pushnotifications

import android.util.Log
import com.example.project_ballin.EntrantList
import com.example.project_ballin.lottery.NotificationBody
import com.example.project_ballin.lottery.SendMessageDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

interface FcmApi {

    @POST("/send")
    suspend fun sendMessage(
        @Body body: SendMessageDto
    )

    @POST("/broadcast")
    suspend fun broadcast(
        @Body body: SendMessageDto
    )
}

fun sendPushToEntrants(
    title: String,
    body: String,
    entrantIDs: List<String>,
    entrantList: EntrantList
) {
    val api = Retrofit.Builder()
        .baseUrl("https://fcm.googleapis.com/fcm/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(FcmApi::class.java)

    CoroutineScope(Dispatchers.IO).launch {
        entrantIDs.forEach { entrantID ->
            val entrant = entrantList.getEntrant(entrantID)
            val token = entrant?.fcmToken
            if (!token.isNullOrBlank()) {
                val dto = SendMessageDto(
                    to = token,
                    notification = NotificationBody(title = title, body = body)
                )
                try {
                    api.sendMessage(dto)
                } catch (e: Exception) {
                    Log.e("PushNotification", "Error sending to $entrantID: ${e.message}")
                }
            }
        }
    }
}
