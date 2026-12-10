package com.royal.pokerclub.backend.clock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files
import java.util.UUID

class ClockStoreTest {
    @Test
    fun configurationAndCommandsPersistAcrossRestart() {
        val directory = Files.createTempDirectory("royal-clock")
        val file = directory.resolve("state.json")
        val store = ClockStore(file.toString())
        val config = ClockConfiguration(
            tournamentId = "tournament-1",
            tournamentTitle = "Турнир",
            structureId = "structure-1",
            levels = listOf(
                ClockLevel(20, 100, 200, 0, false),
                ClockLevel(10, 0, 0, 0, true),
                ClockLevel(20, 200, 400, 0, false)
            )
        )

        val configured = store.saveConfiguration(SaveClockConfigurationRequest(UUID.randomUUID().toString(), 0, config))
        val started = store.execute(ClockCommandRequest(UUID.randomUUID().toString(), configured.version, "start"))
        val paused = store.execute(ClockCommandRequest(UUID.randomUUID().toString(), started.version, "pause"))
        val restored = ClockStore(file.toString()).snapshot()

        assertEquals("tournament-1", restored.configuration?.tournamentId)
        assertEquals(0, restored.currentIndex)
        assertFalse(restored.running)
        assertTrue(restored.pausedRemainingMillis > 0)
        assertEquals(paused.version, restored.version)
    }

    @Test
    fun duplicateCommandDoesNotAdvanceVersionTwice() {
        val file = Files.createTempDirectory("royal-clock-idempotency").resolve("state.json")
        val store = ClockStore(file.toString())
        val config = ClockConfiguration("t1", "T", "s1", listOf(ClockLevel(5, 10, 20, 0, false)))
        val saved = store.saveConfiguration(SaveClockConfigurationRequest(UUID.randomUUID().toString(), 0, config))
        val request = ClockCommandRequest(UUID.randomUUID().toString(), saved.version, "start")

        val first = store.execute(request)
        val duplicate = store.execute(request)

        assertEquals(first.version, duplicate.version)
        assertEquals(first.deadlineEpochMillis, duplicate.deadlineEpochMillis)
    }

    @Test
    fun staleVersionIsRejected() {
        val file = Files.createTempDirectory("royal-clock-version").resolve("state.json")
        val store = ClockStore(file.toString())
        val config = ClockConfiguration("t1", "T", "s1", listOf(ClockLevel(5, 10, 20, 0, false)))
        val saved = store.saveConfiguration(SaveClockConfigurationRequest(UUID.randomUUID().toString(), 0, config))
        store.execute(ClockCommandRequest(UUID.randomUUID().toString(), saved.version, "start"))

        val failure = runCatching {
            store.execute(ClockCommandRequest(UUID.randomUUID().toString(), saved.version, "pause"))
        }.exceptionOrNull()

        assertTrue(failure is ClockConflict)
        assertEquals("clock_version_conflict", failure?.message)
    }

    @Test
    fun overdueDeadlineAdvancesAcrossBreakUsingAbsoluteTime() {
        val file = Files.createTempDirectory("royal-clock-deadline").resolve("state.json")
        var now = 1_000_000L
        val store = ClockStore(file.toString()) { now }
        val config = ClockConfiguration(
            "t1",
            "T",
            "s1",
            listOf(ClockLevel(1, 10, 20, 0, false), ClockLevel(1, 0, 0, 0, true), ClockLevel(1, 20, 40, 0, false))
        )
        val saved = store.saveConfiguration(SaveClockConfigurationRequest(UUID.randomUUID().toString(), 0, config))
        store.execute(ClockCommandRequest(UUID.randomUUID().toString(), saved.version, "start"))
        now += 125_000L

        val advanced = store.snapshot()

        assertEquals(2, advanced.currentIndex)
        assertTrue(advanced.running)
        assertEquals(55_000L, advanced.pausedRemainingMillis)
    }
}
