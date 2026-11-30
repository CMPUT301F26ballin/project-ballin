package com.example.project_ballin.entrant

import kotlin.uuid.Uuid

/**
 * A class that stores all the information of a reservation
 *
 * @property campsiteID the ID of the campsite that the reservation is for
 * @property dates the dates that the reservation is for
 * @property userID the ID of the user that the reservation is for
 * @property cancelled whether the reservation is cancelled or not
 * @property resID the ID of the reservation
 */
data class Reservation(
    var campsiteID: String? = "",
    val dates: List<Long>? = listOf(),
    var userID: String? = "",
    var cancelled: Boolean = false,
    var resID: String = ""
)