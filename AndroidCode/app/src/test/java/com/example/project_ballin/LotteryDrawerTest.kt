package com.example.project_ballin

import com.example.project_ballin.lottery.Lottery
import com.example.project_ballin.lottery.LotteryDrawer
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class LotteryDrawerTest {
    private val sent = mutableListOf<Pair<String, List<String>>>()
    private val notify = { msg: String, _: String, ids: List<String> -> sent += msg to ids.toList(); true }

    private fun lottery(end: Long?, drawn: Boolean = false) = Lottery(
        lotteryID = "L1", numWinners = 2, registrationEnd = end
    ).apply { waitList.addAll(listOf("a", "b", "c", "d"));
        bWinnersDrawn = drawn }

    @Test
    fun lotto_draw_picks_winners() {
        val l = lottery(0L)
        LotteryDrawer().draw(l, notify)

        assertTrue(l.bWinnersDrawn) // lottery is drawn
        assertEquals(2, l.winners.size) // 2 winners picked
        assertEquals(2, l.losers.size) // 2 losers
        assertEquals(setOf("a", "b", "c", "d"), (l.winners + l.losers).toSet()) // winners + losers includes everyone
        assertEquals(2, sent.size) // 2 winner notifications are sent
    }

    @Test
    fun only_draw_overdue_and_undrawn(){
        val past = lottery(0L)
        val future = lottery(Long.MAX_VALUE)
        val done = lottery(0L, drawn = true)
        val drawn = LotteryDrawer().checkOverdueLotteries(listOf(past, future, done), notify)

        assertEquals(listOf(past), drawn) // only the undrawn overdue lottery is drawn
    }
}