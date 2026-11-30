package com.example.project_ballin.lottery

import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore


/**
 * A List connected to the Firestore database that contains
 * every campsite added to the app. Users will access this list
 * or subsets of it through the database.
 *
 * */
class LotteryList {

    private val _lotteries = mutableStateListOf<Lottery>()

    private val db = Firebase.firestore

    /**
     * The path in the database for the lotteries and the
     * snapshot listener that updates the database everytime
     * a new site is added.
     * */
    private val lotteriesRef = db.collection("Lotteries")

    init{
        lotteriesRef.addSnapshotListener { snapshots, error ->
            if(error != null){
                return@addSnapshotListener
            }

            _lotteries.clear()

            snapshots?.documents?.forEach { document->
                val lottery = document.toObject(Lottery::class.java)
                if (lottery != null){
                    _lotteries.add(lottery)
                }
            }
        }
    }

    val lotteries: List<Lottery>
        get() = _lotteries

    /**
     * Adds a lottery to the database
     *
     * @param lottery The lottery object being added
     */
    fun addLottery(lottery: Lottery) {
        lotteriesRef.document(lottery.lotteryID).set(lottery)
    }

    fun getAllLotteries(): List<Lottery> {
        return _lotteries
    }
    fun updateLottery(oldLottery: Lottery, updatedLottery: Lottery) {
        lotteriesRef.document(oldLottery.lotteryID).set(updatedLottery)
    }

    fun deleteLottery(lottery: Lottery) {
        lotteriesRef.document(lottery.lotteryID).delete()
    }

    fun getLottery(ID: String): Lottery? =
        _lotteries.find { it.lotteryID == ID }

    // since lotteries can have multiple owners associated, return true for primary owner only
    fun getOwnerLotteries(ownerID: String): List<Lottery> =
        _lotteries.filter { it.lotteryOwnerID == ownerID }

    fun getCampsiteLotteries(campID:String): List<Lottery> =
        lotteries.filter { campID in it.associatedSites }

    fun enrollUserInLottery(lotteryID: String, entrantID: String){
        val lottery = getLottery(lotteryID)
        val newLottery = getLottery(lotteryID)
        newLottery!!.waitList.add(entrantID)
        updateLottery(lottery!!, newLottery)
    }

    // get an owners secondary lotteries only
    fun getEnrolledGroupLotteries(ownerID: String): List<Lottery> =
        _lotteries.filter { ownerID in it.additionalLotteryOwners }

    // get all group lotteries that you're NOT the primary owner of
    fun getAllGroupLotteries(ownerID: String): List<Lottery> =
        _lotteries.filter { it.multipleOwnerLottery && ownerID != it.lotteryOwnerID  && ownerID !in it.additionalLotteryOwners}

    // get all lotteries an entrant is in
    fun getEntrantLotteries(entrantID: String): List<Lottery> =
        _lotteries.filter { entrantID in it.waitList }

    // leave a lottery waiting list for an entrant
    fun leaveWaitingList(lotteryID: String, entrantID: String){
        val lottery = getLottery(lotteryID)
        val newLottery = getLottery(lotteryID)
        newLottery!!.waitList.remove(entrantID)
        updateLottery(lottery!!, newLottery)
    }

    // update a lottery to remove a selected winner
    fun remWinner(lotteryID: String, entrantID: String){
        val lottery = getLottery(lotteryID)
        val newLottery = getLottery(lotteryID)
        newLottery!!.winners.remove(entrantID)
        updateLottery(lottery!!, newLottery)
    }

    // update a lottery to remove a lottery loser
    fun remLoser(lotteryID: String, entrantID: String){
        val lottery = getLottery(lotteryID)
        val newLottery = getLottery(lotteryID)
        newLottery!!.losers.remove(entrantID)
        updateLottery(lottery!!, newLottery)
    }

    // mark that a lottery has a booked winner
    fun markWinnerBooked(lotteryID: String, entrantID: String) {
        val lottery = getLottery(lotteryID)
        val newlottery = getLottery(lotteryID)
        if (entrantID !in newlottery!!.bookedWinners) newlottery.bookedWinners.add(entrantID)

        updateLottery(lottery!!, newlottery)
    }
}