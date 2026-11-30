package com.example.project_ballin.owner

import com.example.project_ballin.EntrantList
import com.example.project_ballin.OwnerList
import com.example.project_ballin.User
import com.example.project_ballin.entrant.Entrant
import kotlin.uuid.Uuid

/**
 * A class that stores all the information of an entrant
 *
 * owner have a name, phone number, email, device ID, profile picture, and app policy.
 *
 * @property firstName the name of the entrant
 * @property lastName the last name of the owners
 * @property phoneNum the phone number of the owner
 * @property email the email of the owner
 * @property deviceId the device ID of the owner
 * @property profilePic the profile picture of the owner
 * @property userID the user ID of the owner
 * @property enableNotifications the notification permission state of the owner
 * @property campsitesOwned the list of campsites owned by the owner
 *
 */

data class Owner(
    override var firstName: String = "",
    override var lastName: String = "",
    override var phoneNum: String = "",
    override var email: String = "",
    override val deviceId: String = "",
    override var profilePic: String = "",
    override val userID: String = Uuid.random().toString(),
    override var enableNotifications: Boolean = false,
    val campsitesOwned: MutableList<String> = mutableListOf(),
) : User{
    override fun updateDetails(
        firstName: String,
        lastName: String,
        phoneNum: String,
        email: String,
        profilePic: String,
        deviceId: String,
        enableNotifications: Boolean
    ): Owner = copy(
        firstName = firstName,
        lastName = lastName,
        phoneNum = phoneNum,
        email = email,
        profilePic = profilePic,
        deviceId = deviceId,
        enableNotifications = enableNotifications
    )
    override fun deleteProfile() {
        OwnerList().deleteOwner(this)
    }
    override fun editProfile() {
        OwnerList().updateOwner(this)
    }
    override fun createProfile() {
        OwnerList().addOwner(this)
    }
}