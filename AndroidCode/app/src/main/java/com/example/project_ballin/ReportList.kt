package com.example.project_ballin

import androidx.compose.runtime.mutableStateListOf
import com.example.project_ballin.lottery.LotteryList
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

/**
 * A list that that stores all the reports of users
 */
open class ReportList {
    private val _reports = mutableStateListOf<Report>()

    private val db = Firebase.firestore

    /**
     * The path in the database for the user reports and the
     * snapshot listener that updates the database everytime
     * a new report is added.
     *
     */
    private val reportsRef = db.collection("Reports")

    init {
        reportsRef.addSnapshotListener { snapshots, error ->
            if (error != null) {
                return@addSnapshotListener
            }

            _reports.clear()

            snapshots?.documents?.forEach { document ->
                val report = document.toObject(Report::class.java)
                if (report != null) {
                    _reports.add(report)
                }
            }
        }
    }

    val reports: List<Report>
        get() = _reports

    /**
     * Adds a report to the database
     *
     * @param report The report being added
     */
    fun addReport(report: Report) {
        reportsRef.document(report.ID).set(report)
    }

    fun getAllReports(): List<Report> {
        return reports
    }

    /**
     * Gets a report from the database with specific ID
     *
     * @param reportID the ID of the reported ID to get
     */
    fun getReport(reportID: String): Report? =
        _reports.find { it.ID == reportID }


    /**
     * Gets a report from the database related to the subject given
     *
     * @param reportSubject the subject of the report to get
     * @return a list of reports related to subject
     */
    fun getReportsInSubject(reportSubject: String): List<Report> {
        var returnList = mutableStateListOf<Report>()
        reports.forEach { report ->
            if (report.reportSubject == reportSubject) {
                returnList.add(report)
            }
        }
        return returnList
    }

    /**
     * Deletes a report from the database
     *
     * @param report The report being deleted
     */
    fun deleteReport(report: Report) {
        reportsRef.document(report.ID).delete()
    }

    // DELETIONS FOR EACH SUBJECT MUST CASCADE DELETE
    /**
     * Specific deletion for the report in the database
     * that is in subject rating
     */
    fun deleteReportInSubjectRating(report: Report) {
        deleteReport(report)
        RatingList().getRating(report.idBeingReported)?.let {
            RatingList().deleteRating(report.idBeingReported)
        }
    }

    /**
     * Specific deletion for the report in the database
     * that is in subject review
     */
    fun deleteReportInSubjectReview(report: Report) {
        deleteReport(report)
        ReviewList().getReview(report.idBeingReported)?.let {
            ReviewList().deleteReview(report.idBeingReported)
        }
    }

    /**
     * Specific deletion for the report in the database
     * that is in subject campsite owner
     */
    fun deleteReportInSubjectOwner(report: Report) {
        val ownerID = report.idBeingReported

        // CASCADE THE DELTION IN REPORT LIST
        for (report in getAllReports()) {
            if (report.idBeingReported == ownerID) {
                ReportList().deleteReport(report)
            }
        }

        // CASCADE THE DELETION IN CAMPSITE LIST
        val ownerCampsiteList = CampsiteList().getOwnerSites(ownerID)
        for (campsite in ownerCampsiteList) {
            CampsiteList().deleteCampsite(campsite)
            // CASCADE THE DELETION IN RATING LIST
            for (rating in RatingList().getRatingsFromCampsite(campsite.ID)) {
                RatingList().deleteRating(rating.ID)
            }
            // CASCADE THE DELETION IN REVIEW LIST
            for (review in ReviewList().getReviewsFromCampsite(campsite.ID)) {
                ReviewList().deleteReview(review.ID)
            }
        }

        // CASCADE THE DELETION IN MESSAGE LIST
        for (message in MessageList().getAllMessages()) {
            if (message.senderID == ownerID || message.recipientID == ownerID) {
                MessageList().deleteMessage(message)
            }
        }

        // CASCADE THE DELETION IN NOTIFICATION LIST
        for (notification in NotificationList().getAllNotifications()) {
            if (notification.recipientID == ownerID) {
                NotificationList().deleteNotification(notification)
            }
        }

        // CASCADE THE DELETION IN LOTTERY LIST
        val ownerLotteries = LotteryList().getOwnerLotteries(ownerID)
        for (lottery in ownerLotteries) {
            LotteryList().deleteLottery(lottery)
        }

        // CASCADE THE DELETION IN OWNER LIST
        OwnerList().getOwner(ownerID)?.let { OwnerList().deleteOwner(it) }
    }
}