package com.royal.pokerclub.backend.clock

import kotlinx.serialization.Serializable

@Serializable
data class ClockLevel(
    val durationMinutes: Int,
    val smallBlind: Int,
    val bigBlind: Int,
    val ante: Int,
    val isBreak: Boolean
)

@Serializable
data class ClockConfiguration(
    val tournamentId: String,
    val tournamentTitle: String,
    val structureId: String,
    val levels: List<ClockLevel>
)

@Serializable
data class ClockSnapshot(
    val version: Long = 0,
    val commandIds: List<String> = emptyList(),
    val configuration: ClockConfiguration? = null,
    val currentIndex: Int = 0,
    val running: Boolean = false,
    val deadlineEpochMillis: Long? = null,
    val pausedRemainingMillis: Long = 0,
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
)

@Serializable
data class SaveClockConfigurationRequest(
    val commandId: String,
    val expectedVersion: Long,
    val configuration: ClockConfiguration
)

@Serializable
data class ClockCommandRequest(
    val commandId: String,
    val expectedVersion: Long,
    val command: String,
    val amountSeconds: Long = 60
)

@Serializable
data class AdminSessionResponse(val sessionToken: String, val expiresAtEpochMillis: Long)

@Serializable
data class ViewerTokenResponse(val viewerToken: String, val expiresAtEpochMillis: Long)

@Serializable
data class ClockErrorResponse(val error: String, val currentVersion: Long? = null)
