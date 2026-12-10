package com.royal.pokerclub

import com.royal.pokerclub.domain.model.PokerClockLevel
import com.royal.pokerclub.domain.model.PokerClockSnapshot
import com.royal.pokerclub.domain.model.PokerClockStateMachine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PokerClockStateMachineTest {
    private fun snapshot(running: Boolean = false) = PokerClockSnapshot(
        tournamentId = "tournament",
        levels = listOf(
            PokerClockLevel(10, 50, 100, 0, false),
            PokerClockLevel(5, 0, 0, 0, true),
            PokerClockLevel(10, 100, 200, 0, false)
        ),
        currentIndex = 0,
        running = running,
        deadlineEpochMillis = if (running) 10_000L else null,
        pausedRemainingMillis = 10_000L
    )

    @Test
    fun pauseAndResumeUseDeadlineAndPreserveTime() {
        val paused = PokerClockStateMachine.setRunning(snapshot(true), false, 4_000L)
        assertFalse(paused.running)
        assertEquals(6_000L, paused.pausedRemainingMillis)
        val resumed = PokerClockStateMachine.setRunning(paused, true, 20_000L)
        assertEquals(26_000L, resumed.deadlineEpochMillis)
    }

    @Test
    fun lateTickAdvancesAcrossBreakToCurrentLevel() {
        val advanced = PokerClockStateMachine.advanceAt(snapshot(true), 905_000L)
        assertEquals(2, advanced.currentIndex)
        assertEquals(910_000L, advanced.deadlineEpochMillis)
        assertTrue(advanced.running)
    }

    @Test
    fun timerStopsAfterLastLevelExpires() {
        val state = snapshot(true).copy(currentIndex = 2, deadlineEpochMillis = 10_000L)
        val stopped = PokerClockStateMachine.advanceAt(state, 10_001L)
        assertFalse(stopped.running)
        assertEquals(0L, stopped.pausedRemainingMillis)
    }

    @Test
    fun adjustingPausedTimeNeverMakesItNegative() {
        val adjusted = PokerClockStateMachine.adjust(snapshot(), -20_000L, 0L)
        assertEquals(0L, adjusted.pausedRemainingMillis)
    }
}
