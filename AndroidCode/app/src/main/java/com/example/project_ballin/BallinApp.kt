package com.example.project_ballin

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.project_ballin.admin.adminui.AdminSwitchModesScreen
import com.example.project_ballin.admin.adminui.AdminViolationChoiceScreen
import com.example.project_ballin.admin.adminui.AdminViolationListScreen
import com.example.project_ballin.admin.adminui.NotificationDetailScreen
import com.example.project_ballin.admin.adminui.NotificationListScreen
import com.example.project_ballin.entrant.Entrant
import com.example.project_ballin.entrant.QRCodeScanner
import com.example.project_ballin.entrant.Reservation
import com.example.project_ballin.entrant.entantui.ActiveReservationScreen
import com.example.project_ballin.entrant.entantui.EntrantBookingConfirmation
import com.example.project_ballin.entrant.entantui.EntrantBrowseCampsites
import com.example.project_ballin.entrant.entantui.EntrantBrowseReservations
import com.example.project_ballin.entrant.entantui.EntrantConfirmBooking
import com.example.project_ballin.entrant.entantui.EntrantLeaveCampsiteReview
import com.example.project_ballin.entrant.entantui.EntrantNotificationListScreen
import com.example.project_ballin.entrant.entantui.EntrantSiteBooker
import com.example.project_ballin.entrant.entantui.EntrantSiteSelector
import com.example.project_ballin.entrant.entantui.MainEntrantMenu
import com.example.project_ballin.entrant.entantui.PastReservationScreen
import com.example.project_ballin.lottery.Lottery
import com.example.project_ballin.lottery.LotteryDrawer
import com.example.project_ballin.lottery.LotteryList
//import com.example.project_ballin.owner.ownerUI.CampsiteDetailScreen commented out cuz its giving me an error -Nick
import com.example.project_ballin.owner.ownerUI.CampsiteInputScreen
import com.example.project_ballin.owner.ownerUI.CampsiteListScreen
import com.example.project_ballin.owner.ownerUI.LotteryDetailScreen
import com.example.project_ballin.owner.ownerUI.LotteryListScreen
import com.example.project_ballin.owner.ownerUI.MainOwnerMenu
import com.example.project_ballin.owner.ownerUI.OwnerReservationScreen
import com.example.project_ballin.reusableui.PolicyGuidelinesScreen
import com.example.project_ballin.reusableui.UserProfile
import com.example.project_ballin.reusableui.UserReportScreen
import com.example.project_ballin.owner.ownerUI.NotificationSendScreen
import com.example.project_ballin.owner.ownerUI.OwnerNotificationListScreen
import com.example.project_ballin.owner.ownerUI.WaitlistListScreen

/**
 * The main class that houses the NavHost for the nav controller. All screen changes go through this class view.
 * */
class BallinApp() {
    /**
     * The main composable function that holds the mappings for the navController.
     * Any function that calls navController to a new location passes through here
     *
     *
     *
     * Sources Used:
     *
     * Title: Pass Arguments to Destinations : Jetpack Compose Navigation
     * Author: Sagar Malhotra
     * Published: April 15, 2023
     * https://sagar0-0.medium.com/pass-arguments-to-destinations-jetpack-compose-navigation-7c29d4c73ce5
     *
     * Title: Passing data between screens | Navigation : Jetpack Compose - 34
     * Posted By: CodeTutor
     * Date: Feb 28, 2024
     * https://www.youtube.com/watch?v=AoU9EoHWpno
     *
     *
     *
     * */


    @SuppressLint("NotConstructor")
    @Composable
    fun BallinApp() {


        val navController = rememberNavController()
        // remember = only create one ProfileList
        val campsiteList = remember { CampsiteList() }
        val messageList = remember { MessageList() }
        val profileList = remember { ProfileList() }
        val entrantList = remember { EntrantList() }
        val notificationList = remember { NotificationList {id -> entrantList.getEntrant(id)?.enableNotifications != false} }
        val ownerList = remember { OwnerList() }
        val adminList = remember { AdminList() }
        val lotteryList = remember { LotteryList() }
        val userReportList = remember { ReportList() }
        val reservationList = remember { ReservationList() }
        val reviewList = remember { ReviewList() }
        val ratingList = remember{ RatingList() }

        val notif = { id: String ->
            lotteryList.getEntrantLotteries(id).any { lottery ->
                ((id in lottery.winners && id !in lottery.bookedWinners) || id in lottery.losers) && entrantList.getNotificationPermissions(id)
            }
        }

        val notifBell = { id: String ->
            notificationList.hasUnseenNotifs(id, entrantList.getEntrant(id)?.lastNotifsSeen ?: 0L) && entrantList.getNotificationPermissions(id)
        }


        var currentEntrant by remember {
            mutableStateOf<Entrant?>(null)
        }

        val campsiteInputScreen = CampsiteInputScreen()
        val campsiteDetailScreen = CampsiteDetailScreen()
        val campsiteListScreen = CampsiteListScreen()

        val QRCodeScanner = QRCodeScanner()

        //PROFILE SCREEN OBJECTS
        //val editProfileScreen = EditProfileScreen()

        //MENU SCREEN OBJECTS
        val mainOwnerMenu = MainOwnerMenu()
        val mainAdminMenu = MainAdminMenu()
        val mainEntrantMenu = MainEntrantMenu()

        val entrantBrowseCampsites = EntrantBrowseCampsites()
        val entrantLotteryList = EntrantLotteryListScreen()
        val entrantNotificationListScreen = EntrantNotificationListScreen()

        val signUpScreen = SignUp()
        val userProfile = UserProfile()

        //RESERVATION SCREEN OBJECTS
        val ownerReservationScreen = OwnerReservationScreen()
        val reservationDetailScreen = ReservationDetailScreen()

        //MessagingScreen
        val messagingScreen = MessagingScreen()
        val conversationListScreen = com.example.project_ballin.reusableui.ConversationListScreen()

        //Reporting/Violation Screens
        val adminViolationChoiceScreen = AdminViolationChoiceScreen()
        val adminViolationListScreen = AdminViolationListScreen()
        val adminViolationDetailScreen = AdminViolationDetailScreen()



        NavHost(navController = navController, startDestination = "signup") {
            composable("signup") { signUpScreen.Signup(navController) }
            composable("createprofile") { userProfile.CreateProfile(navController) }
            composable("editprofile") { userProfile.EditProfile(navController) }


            composable("OwnerMenu/{OwnerID}") {
                val ownerIDString = it.arguments!!.getString("OwnerID")!!
                val hasAdminPrivileges = (adminList.getAdmin(ownerIDString!!) != null)
                mainOwnerMenu.OwnerMenuScreen(
                    navController, ownerIDString,
                    hasAdminPrivileges,
                    checkOverdueLotteries = {
                        val drawn = LotteryDrawer().checkOverdueLotteries(
                            lotteryList.getAllLotteries()
                        ) { msg, lotteryID, ids ->
                            notificationList.sendToEntrants(msg, "", ids
                            ) }
                        drawn.forEach { lotteryList.updateLottery(it, it)}
                    }
                )
            }

            composable("CampsiteListScreen/{OwnerID}") {
                val ownerIDString = it.arguments!!.getString("OwnerID")
                campsiteListScreen.CampsiteListScreen(
                    navController,
                    ownerIDString!!,
                    getOwnerSites = { campsiteList.getOwnerSites(it) })
            }

            composable("CampsiteDetailScreen/{CampID}/{userID}") {
                val siteIDString = it.arguments!!.getString("CampID")
                val campsite = campsiteList.getCampsite(siteIDString!!)
                val userID = it.arguments!!.getString("userID")
                campsiteDetailScreen.CampsiteDetailScreen(navController, campsite!!, userID!!, onGetBookedDates = {
                    val resList = reservationList.getReservationsAfter(siteIDString, System.currentTimeMillis())
                    val returnList = mutableListOf<Long>()
                    resList.forEach { res->
                        res.dates!!.forEach { date-> returnList.add(date) }

                    }
                        returnList

                })
            }

            composable("ownerReservationScreen/{CampID}/{Type}/{OwnerID}") {
                val siteIDString = it.arguments!!.getString("CampID")
                val type = it.arguments!!.getString("Type")
                var resList = listOf<Reservation>()
                val ownerID = it.arguments!!.getString("OwnerID")



                if (type == "Past") {
                    resList = reservationList.getReservationsBefore(
                        siteIDString!!,
                        System.currentTimeMillis()
                    )
                } else if (type == "Active") {
                    resList = reservationList.getReservationsAfter(
                        siteIDString!!,
                        System.currentTimeMillis()
                    )
                } else if (type == "Cancelled") {
                    resList = reservationList.getCancelledReservations(siteIDString!!)
                }

                ownerReservationScreen.OwnerReservationScreen(
                    navController,
                    resList,
                    ownerID!!,
                    true,
                    onGetReserver = { entrantList.getEntrant(it)!! }
                )

            }

            composable("AllOwnerCampReservations/{OwnerID}") {
                val ownerIDString = it.arguments!!.getString("OwnerID")
                val resList = mutableListOf<Reservation>()
                val campList: List<Campsite> = campsiteList.getOwnerSites(ownerIDString!!)
                campList.forEach { campsite ->
                    val tempResList = reservationList.getReservationsAfter(
                        campsite.ID,
                        System.currentTimeMillis()
                    )
                    tempResList.forEach { res -> resList.add(res) }
                }
                ownerReservationScreen.OwnerReservationScreen(
                    navController,
                    resList,
                    ownerIDString,
                    true,
                    onGetReserver = {entrantList.getEntrant(it)!!}
                )

            }

            composable("EntrantNotificationListScreen/{entrantID}"){
                val entrantID = it.arguments!!.getString("entrantID")
                val entrantNotifs = notificationList.getAllNotifications()
                    .filter { it.recipientID == entrantID }

                val newest = entrantNotifs.maxOfOrNull { n -> n.dateSent }
                LaunchedEffect(newest) {
                    if (newest != null) entrantList.markNotifsSeen(entrantID!!, newest)
                }

                entrantNotificationListScreen.EntrantNotificationListScreen(
                    navController = navController,
                    entrantNotifs
                )
            }


            composable("reservationDetailScreen/{resID}/{OwnerID}") {
                val resIDString = it.arguments!!.getString("resID")
                val res = reservationList.getReservation(resIDString!!)
                val ownerID = it.arguments!!.getString("OwnerID")

                reservationDetailScreen.ReservationDetailScreen(
                    navController,
                    res!!,
                    ownerID!!,
                    onCancel = {
                        reservationList.cancelReservation(res)
                        val siteName = campsiteList.getCampsite(res.campsiteID ?: "")?.name ?: "your campsite"
                        notificationList.sendToEntrants(
                            "Your reservation at ${siteName} has been cancelled",
                            "",
                            listOfNotNull(res.userID)
                        )
                    },
                    onGetEntrant = {entrantList.getEntrant(it)},
                    onGetCampsite = {campsiteList.getCampsite(it)})
            }

            composable("messageListScreen/{senderID}") {
                val senderID = it.arguments!!.getString("senderID")

                val conversations = messageList.getConversations(senderID!!)

                conversationListScreen.MessageListScreen(
                    navController,
                    senderID,
                    conversations,
                    onGetUserName = {
                        val returnString: String
                        val entrant = entrantList.getEntrant(it)
                        if(entrant == null){
                            returnString = ownerList.getOwner(it)!!.firstName
                        }
                        else{
                            returnString = entrant.firstName
                        }
                        returnString
                    }

                    )

            }

            composable("messagingScreen/{senderID}/{receiverID}") {
                val senderID = it.arguments!!.getString("senderID")
                val receiverID = it.arguments!!.getString("receiverID")

                var recipientName: String
                val user = entrantList.getEntrant(receiverID!!)
                if(user == null){
                    val user = ownerList.getOwner(receiverID)
                    recipientName = user!!.firstName
                }
                else{
                    recipientName = user.firstName
                }


                messagingScreen.MessagingScreen(navController, senderID!!, receiverID!!, recipientName,
                    onAddMessage = {senderID, receiverID, messageContent -> messageList.addMessage(
                        Message(
                            senderID = senderID,
                            recipientID = receiverID,
                            content = messageContent,
                            dateSent = System.currentTimeMillis()
                        ))},
                    onGetMessages = {senderID, receiverID -> messageList.getMessagesBetween(senderID, receiverID)},
                    // For the report button: the person being messaged is an entrant unless they're only in the owner list
                    receiverRole = if (user != null) "Entrant" else "Owner"
                    )


            }

            composable("CampsiteInputScreen/{CampID}/{OwnerID}") {
                val siteIDString = it.arguments?.getString("CampID")
                var campsite: Campsite?
                if (siteIDString == null || siteIDString == "none") {
                    Log.d("navigation", "no campsite")
                    campsite = null
                } else {
                    campsite = campsiteList.getCampsite(siteIDString)
                }
                val ownerID = it.arguments!!.getString("OwnerID")

                Log.d("navigation", "To input!")

                campsiteInputScreen.CampsiteInputScreen(
                    navController, campsite, ownerID!!,
                    addSite = {
                        Log.d("Site Addition", "Adding Site")
                        campsiteList.addCampsite(it)
                        navController.popBackStack()
                    },
                    updateSite = { oldSite, newSite ->
                        campsiteList.updateCampsite(
                            oldSite = oldSite,
                            newSite
                        )
                        navController.popBackStack()
                    })
            }
            composable("CampsiteActiveReservations/{SiteID}") {
                val siteIDString = it.arguments!!.getString("SiteID")

            }

            composable("LotteryListScreen/{OwnerID}") {
                val ownerID = it.arguments!!.getString("OwnerID")
                LotteryListScreen().LotteryListScreen(
                    navController,
                    ownerID!!,
                    ownerLotteries = lotteryList.getOwnerLotteries(ownerID).filter{
                        !it.bWinnersDrawn },
                    groupLotteries = lotteryList.getAllGroupLotteries(ownerID).filter{
                        !it.bWinnersDrawn },
                    enrolledGroupLotteries = lotteryList.getEnrolledGroupLotteries(ownerID).filter{
                        !it.bWinnersDrawn },
                    getCampsite = { campsiteList.getCampsite(it) }
                )
            }

            composable("CampsiteLotteryScreen/{userID}/{siteID}"){
                val userID = it.arguments!!.getString("userID")
                val siteID = it.arguments!!.getString("siteID")

                entrantLotteryList.EntrantLotteryListScreen(
                    navController,
                    userID!!,
                    siteID!!,
                    getLotteries = {lotteryList.getCampsiteLotteries(it)},
                    onEnroll = {lotteryID, entrantID -> lotteryList.enrollUserInLottery(lotteryID, entrantID)}
                    )

            }

            composable(
                "LotteryDetailScreen/{OwnerID}?LotteryID={LotteryID}",
                arguments = listOf(navArgument("LotteryID") {
                    nullable = true
                    defaultValue = null
                })
            ) {
                val ownerID = it.arguments!!.getString("OwnerID")
                val lotteryID = it.arguments?.getString("LotteryID")
                val lottery: Lottery? =
                    if (lotteryID == null) null else lotteryList.getLottery(lotteryID)
                LotteryDetailScreen().LotteryDetailScreen(
                    navController, lottery, ownerID!!,
                    ownerSites = campsiteList.getOwnerSites(ownerID),
                    getCampsite = { campsiteList.getCampsite(it) },
                    addLottery = { lotteryList.addLottery(it) },
                    updateLottery = { old, new -> lotteryList.updateLottery(old, new) },
                    drawLottery = { lotto ->
                        LotteryDrawer().draw(lotto) { msg, id, ids ->
                            notificationList.sendToEntrants(msg, "", ids)
                        }
                        lotteryList.updateLottery(lotto, lotto)
                    })
            }

            composable("NotificationSendScreen/{OwnerID}/{LotteryID}") {
                val ownerID = it.arguments!!.getString("OwnerID")!!
                val lotteryID = it.arguments!!.getString("LotteryID")!!
                NotificationSendScreen().NotificationSendScreen(
                    navController,
                    ownerID,
                    lotteryID,
                    sendNotification = { content ->
                        val entrantIDs = lotteryList.getLottery(lotteryID)?.waitList?.toList() ?: emptyList()
                        notificationList.sendToEntrants(content, lotteryID, entrantIDs)
                    }
                )
            }

            composable("OwnerNotificationListScreen/{OwnerID}") {
                val ownerID = it.arguments!!.getString("OwnerID")!!
                val ownerEnrolledLotteries = lotteryList.getOwnerLotteries(ownerID) + lotteryList.getEnrolledGroupLotteries(ownerID)
                val ownerLotteryIDs = ownerEnrolledLotteries.map{
                        l -> l.lotteryID
                }
                val notifs = notificationList.getAllNotifications()
                    .filter { it.lotteryID in ownerLotteryIDs }
                    .distinctBy { it.lotteryID to it.dateSent to it.content }
                OwnerNotificationListScreen().OwnerNotificationListScreen(
                    navController,
                    ownerID,
                    notifs
                )
            }

            composable("WaitlistListScreen/{LotteryID}"){
                val lotteryID = it.arguments!!.getString("LotteryID")!!
                val entrantIDs = lotteryList.getLottery(lotteryID)?.waitList ?: emptyList()
                val entrants = entrantIDs.mapNotNull { id ->
                    entrantList.getEntrant(id)
                }
                WaitlistListScreen().WaitlistListScreen(
                    navController,
                    entrants,
                    reservationList
                )
            }

            composable("AdminMenu/{AdminID}") {
                val adminIDString = it.arguments!!.getString("AdminID")
                mainAdminMenu.AdminMenuScreen(navController, adminIDString!!)
            }

            composable("AdminCampsites") {
                AdminCampsiteScreens().AdminCampsiteListScreen(
                    navController,
                    campsites = campsiteList.campsites,
                    onDelete = { campsiteList.deleteCampsite(it) }
                )
            }

            composable("AdminCampsiteDetail/{CampID}") {
                val siteID = it.arguments?.getString("CampID") ?: ""
                AdminCampsiteScreens().AdminCampsiteDetailScreen(
                    navController,
                    site = campsiteList.getCampsite(siteID),
                    onDelete = { campsiteList.deleteCampsite(it) }
                )
            }

            composable("AdminImages") {
                val adminImageScreens = AdminImageScreens()
                adminImageScreens.AdminImageListScreen(
                    navController,
                    campsites = campsiteList.campsites,
                    onRemove = { image ->
                        adminImageScreens.removeImage(image) { oldSite, newSite ->
                            campsiteList.updateCampsite(oldSite, newSite)
                        }
                    }
                )
            }

            composable("AdminQRCodes") {
                AdminQRCodeScreens().AdminQRCodeListScreen(
                    navController,
                    campsites = campsiteList.campsites
                )
            }

            composable("AdminProfiles") {
                AdminProfilesScreens().AdminProfileListScreen(
                    navController,
                    profiles = profileList.profiles,
                    onDelete = { profileList.deleteProfile(it) }
                )
            }

            composable("AdminProfileDetail/{UserID}") {
                val userID = it.arguments?.getString("UserID") ?: ""
                AdminProfilesScreens().AdminProfileDetailScreen(
                    navController,
                    profile = profileList.getProfile(userID),
                    onDelete = { profileList.deleteProfile(it) }
                )
            }

            composable("AdminMessages") {
                MessageListScreen().MessageList(
                    navController,
                    messageList.getAllMessages(),
                    onDelete = { messageList.deleteMessage(it) }
                )
            }

            composable("AdminMessageDetails/{MessageID}") {
                val messageID = it.arguments!!.getString("MessageID")
                val message = messageList.getMessage(messageID!!)
                if (message != null) {
                    MessageDetailScreen().MessageDetail(
                        navController,
                        message,
                        onDelete = { messageList.deleteMessage(it) }
                    )
                }
            }

            composable("AdminNotifications") {
                NotificationListScreen().NotificationList(
                    navController,
                    notificationList.getAllNotifications(),
                    onDelete = { notificationList.deleteNotification(it) }
                )
            }

            composable("AdminNotificationDetails/{NotificationID}") {
                val notificationID = it.arguments!!.getString("NotificationID")
                val notification = notificationList.getNotification(notificationID!!)
                if (notification != null) {
                    NotificationDetailScreen().NotificationDetail(
                        navController,
                        notification,
                        onDelete = { notificationList.deleteNotification(it) })
                }
            }

            composable("AdminViolationChoice") {
                adminViolationChoiceScreen.AdminViolationChoice(navController)
            }

            composable("AdminViolationList/{subject}") {
                val subject = it.arguments!!.getString("subject")
                val reportsFromSubject = userReportList.getReportsInSubject(subject!!)
                adminViolationListScreen.AdminViolationList(
                    navController,
                    reportsFromSubject,
                    onDelete = {  report ->
                        when (subject) {
                            "Campsite Owner" -> {
                                userReportList.deleteReportInSubjectOwner(report)
                            }
                            "Review" -> {
                                userReportList.deleteReportInSubjectReview(report)
                            }
                            "Rating" -> {
                                userReportList.deleteReportInSubjectRating(report)
                            }
                        }
                    }
                )
            }

            composable("AdminViolationDetail/{reportID}") {
                val reportID = it.arguments!!.getString("reportID")
                val report = userReportList.getReport(reportID!!)
                adminViolationDetailScreen.AdminViolationDetail(
                    navController,
                    report!!,
                    onDelete = { report ->
                        when (report.reportSubject) {
                            "Campsite Owner" -> {
                                userReportList.deleteReportInSubjectOwner(report)
                            }
                            "Review" -> {
                                userReportList.deleteReportInSubjectReview(report)
                            }
                            "Rating" -> {
                                userReportList.deleteReportInSubjectRating(report)
                            }
                        }
                    }
                )
            }

            composable("EntrantMenu/{EntrantID}") {
                val entrantIDString = it.arguments!!.getString("EntrantID")
                currentEntrant = entrantList.getEntrant(entrantIDString!!)
                mainEntrantMenu.EntrantMenuScreen(
                    navController,
                    entrantIDString,
                    needsNotif = notif(entrantIDString),
                    hasUnseenNotifs = notifBell(entrantIDString),
                    onGetUnseenNotifs = {notificationList.getUnseenNotifs(it, entrantList.getEntrant(it)?.lastNotifsSeen!! )}
                )
                val hasAdminPrivileges = (adminList.getAdmin(entrantIDString) != null)
                mainEntrantMenu.EntrantMenuScreen(
                    navController,
                    entrantIDString,
                    hasAdminPrivileges,
                    needsNotif = notif(entrantIDString),
                    hasUnseenNotifs = notifBell(entrantIDString),
                    onGetUnseenNotifs = {notificationList.getUnseenNotifs(it, entrantList.getEntrant(it)?.lastNotifsSeen!! )}
                )
            }

            composable("AdminSwitchModes/{AdminID}") {
                val AdminID = it.arguments!!.getString("AdminID")
                AdminSwitchModesScreen().AdminSwitchModes(AdminID!!, navController, entrantList, ownerList, adminList)
            }

            composable("UserReportScreen/{subjectReport}/{clickedID}") {
                val subjectReport = it.arguments!!.getString("subjectReport")
                val clickedID = it.arguments!!.getString("clickedID")
                UserReportScreen().UserReportReason(
                    navController,
                    subjectReport!!,
                    clickedID!!,
                    onAdd = { userReportList.addReport(it) }
                )
            }

            composable("EntrantBrowseReservations") {
                val entrant = currentEntrant
                if (entrant != null) {
                    EntrantBrowseReservations().BrowseReservations(
                        navController,
                        getCampsite = { campsiteList.getCampsite(it) },
                        entrant,
                        getLotteries = { lotteryList.getEntrantLotteries(entrant.userID) },
                        onLeaveLottery = { lottery, entrant ->
                            lotteryList.leaveWaitingList(lottery, entrant)
                        },
                        onDeclineWinning = { lottery, entrant ->
                            lotteryList.remWinner(lottery, entrant)
                        }
                    )
                }
            }

            composable("ActiveReservationScreen") {
                val entrant = currentEntrant
                if (entrant != null) {
                    ActiveReservationScreen().ActiveReservations(
                        navController,
                        entrant,
                        getCampsite = { campsiteList.getCampsite(it) },
                        getCurrentReservations = { reservationList.getCurrentReservationsForEntrant(entrant.userID) },
                        getActiveLotteries = {
                            lotteryList.getEntrantLotteries(entrant.userID).filter {
                                entrant.userID !in it.winners && entrant.userID !in it.losers
                            }
                        },
                        onLeaveLottery = { lottery, entrant ->
                            lotteryList.leaveWaitingList(lottery.lotteryID, entrant.userID)
                        },
                        onLeaveReservation = { reservation ->
                            reservationList.cancelReservation(reservation)
                            val siteName = campsiteList.getCampsite(reservation.campsiteID ?: "")?.name ?: "your campsite"
                            notificationList.sendToEntrants(
                                "You cancelled your reservation at ${siteName}",
                                "",
                                listOf(entrant.userID)
                            )
                        }
                    )
                }
            }

            composable("PastReservationScreen") {
                val entrant = currentEntrant
                if (entrant != null) {
                    PastReservationScreen().PastReservations(
                        navController,
                        entrant,
                        getCampsite = { campsiteList.getCampsite(it) },
                        getPastReservations = { reservationList.getPastReservationsForEntrant(entrant.userID) },
                        getCancelledReservations = { reservationList.getCancelledReservationsForEntrant(entrant.userID) }
                    )
                }
            }

            composable("EntrantSiteBooker/{campID}/{lotteryID}") { siteToBook ->
                val entrant = currentEntrant
                val campID = siteToBook.arguments?.getString("campID")!!
                val lotteryID = siteToBook.arguments?.getString("lotteryID")!!
                val lottery = lotteryList.getLottery(lotteryID!!)
                val campsite = campsiteList.getCampsite(campID)

                if (entrant != null && lottery != null && campsite != null) {
                    val bookedDates = reservationList.getBookedDates(campID)
                    val freeDates = campsite.availability.filter {
                        it !in bookedDates && it >= lottery.bookingStart!! && it <= lottery.bookingEnd!! }

                    EntrantSiteBooker().SiteBooker(
                        navController,
                        campID!!,
                        entrant,
                        lottery!!,
                        freeDates)
                }
            }

            composable("Browse Campsites"){
                entrantBrowseCampsites.EntrantBrowseCampsites(
                    navController,
                    getCampsites = { campsiteList.campsites },
                    currentEntrant!!.userID
                )
            }

            composable("PoliciesAndGuidelines") {
                PolicyGuidelinesScreen().PolicyGuidelines(navController)
            }

            composable("ScanQRCode/{userID}") {
                val userID = it.arguments?.getString("userID")
                QRCodeScanner.QRCodeScanner(navController, userID!!)
            }

            composable("confirmBooking/{campID}/{chosenDates}/{lotteryID}") {
                val campID = it.arguments?.getString("campID")
                val chosenDates = it.arguments?.getString("chosenDates")
                val lotteryID = it.arguments?.getString("lotteryID")
                if (campID != null) {
                    if (chosenDates != null) {
                        val campsite = campsiteList.getCampsite(campID)
                        val entrant = currentEntrant
                        val chosenDatesList = chosenDates.split(",").map { it.toLong() }
                        val lottery = lotteryList.getLottery(lotteryID!!)

                        EntrantConfirmBooking().ConfirmBooking(
                            navController,
                            campsite!!,
                            entrant!!,
                            chosenDatesList,
                            lottery!!,
                            onAddReservation = { reservationList.addReservation(it) },
                            onBooked = { lotteryID, entrantID ->
                                lotteryList.markWinnerBooked(lotteryID, entrantID)
                                notificationList.sendToEntrants(
                                    "Your booking at ${campsite!!.name} is confirmed",
                                    lotteryID,
                                    listOf(entrantID)
                                )
                            }
                        )
                    }
                }
            }

            composable("siteSelector/{lotteryID}") {
                val lotteryID = it.arguments?.getString("lotteryID")
                val lottery = lotteryList.getLottery(lotteryID!!)
                EntrantSiteSelector().SiteSelector(
                    navController,
                    campsiteList,
                    currentEntrant!!,
                    lottery
                )
            }

            composable("entrantReviewScreen/{campsiteID}") {
                val campsiteID = it.arguments?.getString("campsiteID")
                val entrant = currentEntrant
                if (campsiteID != null && entrant != null) {
                    EntrantLeaveCampsiteReview().EntrantGiveCampsiteReviewScreen(
                        navController,
                        entrant,
                        campsiteID,
                        getReview = { reviewList.getCampsiteReviewFromEntrant( entrant.userID, campsiteID) },
                        getRating = { ratingList.getCampsiteRatingFromEntrant( entrant.userID, campsiteID) },
                        getCampsiteRatings = { ratingList.getRatingsFromCampsite(campsiteID) },
                        onAddRating = { ratingList.addRating(it) },
                        onAddReview = { reviewList.addReview(it) },
                        onUpdateRating = { campsiteID, rating -> campsiteList.updateCampsiteRating(campsiteID, rating) }
                    )
                }
            }

            composable("bookingConfirmationScreen/{reservationID}"){
                val reservationID = it.arguments?.getString("reservationID")
                val reservation = reservationList.getReservation(reservationID!!)
                val campsite = campsiteList.getCampsite(reservation?.campsiteID)
                val entrant = currentEntrant


                EntrantBookingConfirmation().BookingConfirmation(
                    navController,
                    reservation,
                    campsite,
                    entrant,)
            }
        }
    }
}