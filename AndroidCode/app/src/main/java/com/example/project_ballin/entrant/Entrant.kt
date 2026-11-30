package com.example.project_ballin.entrant

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.text.font.FontVariation.Settings
import com.example.project_ballin.EntrantList
import com.example.project_ballin.User
import com.example.project_ballin.lottery.Lottery
import kotlin.uuid.Uuid


/**
 * A class that stores all the information of an entrant
 *
 * Entrants have a name, phone number, email, device ID, profile picture, enable notifications, and last notifs seen.
 *
 * @property firstName the name of the entrant
 * @property lastName the last name of the entrant
 * @property phoneNum the phone number of the entrant
 * @property email the email of the entrant
 * @property deviceId the device ID of the entrant
 * @property profilePic the profile picture of the entrant
 * @property userID the user ID of the entrant
 * @property notificationPermission the notification permission state of the entrant
 * @property lastNotifsSeen the last time the entrant saw notifications
 *
 */


data class Entrant(
    override var firstName: String = "",
    override var lastName: String = "",
    override var phoneNum: String = "",
    override var email: String = "",
    override val deviceId: String = "",
    override var profilePic: String = "",
    override val userID: String = Uuid.random().toString(),
    override var enableNotifications: Boolean = false,
    var lastNotifsSeen: Long = 0L
) : User{
    override fun updateDetails(
        firstName: String,
        lastName: String,
        phoneNum: String,
        email: String,
        profilePic: String,
        deviceId: String,
        enableNotifications: Boolean
    ): Entrant = copy(
        firstName = firstName,
        lastName = lastName,
        phoneNum = phoneNum,
        email = email,
        profilePic = profilePic,
        deviceId = deviceId,
        enableNotifications = enableNotifications
    )
    override fun deleteProfile() {
        EntrantList().deleteEntrant(this)
    }
    override fun editProfile() {
        EntrantList().updateEntrant(this)
    }
    override fun createProfile() {
        EntrantList().addEntrant(this)
    }
}











