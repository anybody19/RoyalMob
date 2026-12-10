package com.royal.pokerclub.domain.model

import java.time.Instant

object TournamentRegistrationWindow {
    fun normalizedDeadline(start: Instant, deadline: Instant): Instant? {
        require(!deadline.isBefore(start))
        return deadline.takeUnless { it == start }
    }

    fun canRegister(status: String, start: Instant, deadline: Instant?, now: Instant): Boolean {
        val activeStatus = status.equals("upcoming", true) || status.equals("active", true)
        val end = deadline ?: start
        return activeStatus && now.isBefore(end)
    }
}
