package com.royal.pokerclub

import com.royal.pokerclub.domain.model.TournamentRegistrationWindow
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentRegistrationWindowTest {
    private val start = Instant.parse("2026-12-10T23:00:00Z")

    @Test
    fun laterDeadlineIsPreservedAcrossMidnight() {
        val deadline = Instant.parse("2026-12-11T01:30:00Z")
        assertEquals(deadline, TournamentRegistrationWindow.normalizedDeadline(start, deadline))
        assertTrue(TournamentRegistrationWindow.canRegister("active", start, deadline, Instant.parse("2026-12-11T01:29:59Z")))
        assertFalse(TournamentRegistrationWindow.canRegister("active", start, deadline, deadline))
    }

    @Test
    fun equalDeadlineMeansNoLateRegistration() {
        assertNull(TournamentRegistrationWindow.normalizedDeadline(start, start))
        assertFalse(TournamentRegistrationWindow.canRegister("upcoming", start, null, start))
    }

    @Test(expected = IllegalArgumentException::class)
    fun earlierDeadlineIsRejected() {
        TournamentRegistrationWindow.normalizedDeadline(start, start.minusSeconds(1))
    }

    @Test
    fun terminalStatusesCannotRegister() {
        val deadline = start.plusSeconds(3600)
        assertFalse(TournamentRegistrationWindow.canRegister("completed", start, deadline, start))
        assertFalse(TournamentRegistrationWindow.canRegister("cancelled", start, deadline, start))
    }
}
