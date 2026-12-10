package com.royal.pokerclub.domain.model

data class PlayerPerformance(
    val userId: String,
    val nickname: String,
    val avatarPath: String?,
    val ratingPosition: Int,
    val points: Int,
    val wins: Int,
    val bountyCount: Int?,
    val tournamentsPlayed: Int,
    val history: List<PlayerTournamentResult>
)

data class PlayerTournamentResult(
    val tournamentId: String,
    val tournamentTitle: String,
    val startTime: String,
    val place: Int?,
    val points: Int,
    val bountyCount: Int? = null
)
