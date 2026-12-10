package com.royal.pokerclub.domain.model

data class TournamentResultRecord(
    val id: String,
    val tournamentId: String,
    val playerId: String,
    val nickname: String,
    val place: Int?,
    val points: Int,
    val prizeDescription: String?,
    val bountyCount: Int?,
    val publishedAt: String?
)
