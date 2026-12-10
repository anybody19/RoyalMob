package com.royal.pokerclub.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class PokerClockSnapshot(
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val structureId: String = "",
    val levels: List<PokerClockLevel> = emptyList(),
    val currentIndex: Int = 0,
    val running: Boolean = false,
    val deadlineEpochMillis: Long? = null,
    val pausedRemainingMillis: Long = 0,
    val version: Long = 0
)

@Serializable
data class PokerClockLevel(
    val durationMinutes: Int,
    val smallBlind: Int,
    val bigBlind: Int,
    val ante: Int,
    val isBreak: Boolean
)
