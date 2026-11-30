package com.example.project_ballin

import java.util.UUID
import kotlin.uuid.Uuid

@OptIn(kotlin.uuid.ExperimentalUuidApi::class)

/**
 * The interface that stores the base data for all user types (Entrant, Owner, and Admin)
 *
 * */
interface User {
    var firstName: String
    var lastName: String
    var phoneNum: String
    var email: String
    val deviceId: String
    val profilePic: String
    val userID: String
    var enableNotifications: Boolean


    /**
     * The function that updates the details entered by the user
     *
     * @param firstName the first name of the user
     * @param lastName the last name of the user
     * @param phoneNum the phone number of the user
     * @param email the email of the user
     * @param profilePic the profile picture Uri of the user
     * @param deviceId the device ID of the user
     * @return returns a user object with updated details
     * */
    fun updateDetails(
        firstName: String = this.firstName,
        lastName: String = this.lastName,
        phoneNum: String = this.phoneNum,
        email: String = this.email,
        profilePic: String = this.profilePic,
        deviceId: String = this.deviceId,
        enableNotifications: Boolean = this.enableNotifications
    ): User

    /**
     * Deletes the given User object from its respective list
     * */

    fun deleteProfile()
    /**
     * Edits the given profile within firebase
     * */
    fun editProfile()
    /**
     * creates the profile of the user
     * */
    fun createProfile()
}