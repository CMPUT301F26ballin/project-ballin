package com.example.project_ballin.lottery

import android.util.Log
import kotlin.String

/**
 * A class that draws the winners for a lottery, and
 * removes the winners from the pool after being drawn
 *
 */
class LotteryDrawer {

    /**
     * A function to check all lotteries, see if they're overdue, and draw winners if so
     * @param lotteries the List of lotteries to check
     * @param notify the function to send a notification to an entrant
     */
    fun checkOverdueLotteries(
        lotteries: List<Lottery>,
        notify: (message: String, lotteryID: String, entrantIDs: List<String>) -> Boolean): List<Lottery>
    {
        val now: Long = System.currentTimeMillis()
        val overdue = mutableListOf<Lottery>()
        lotteries.forEach { lottery ->
            lottery.registrationEnd?.let {
                if (it <= now && !lottery.bWinnersDrawn) {
                    // lottery overdue and undrawn
                    draw(lottery, notify)
                    overdue += lottery
                }
            }
        }

        return overdue
    }

    /**
     * The lottery draw function
     * Updates bWinnersDrawn, copies entrant ids from waitlist to winners and losers
     * @param the lottery to draw from
     * @param notify the notification function to send a message to an entrant
     */
    fun draw(
        lottery: Lottery,
        notify: (message: String, lotteryID: String, entrantIDs: List<String>) -> Boolean): List<String>
    {
        lottery.bWinnersDrawn = true
        val winners = lottery.waitList.shuffled().take(lottery.numWinners)
        winners.forEach {
            //lottery.waitList.remove(it)
            lottery.addWinner(it)
        }
        notify("Congratulation! You won a lottery!",
            lottery.lotteryID,
            lottery.winners)

        // Everyone still on the waitlist lost
        lottery.waitList.toList().forEach {
            //lottery.waitList.remove(it)
            if (it !in winners) {
                lottery.addLoser(it)
            }
        }
        notify("Sorry! You didn't win the lottery.",
            lottery.lotteryID,
            lottery.losers)
        return winners
    }
}