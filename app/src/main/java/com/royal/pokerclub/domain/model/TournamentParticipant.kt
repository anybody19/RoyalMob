package com.royal.pokerclub.domain.model

data class TournamentParticipant(
    val id: String,
    val tournamentId: String,
    val playerId: String,
    val nickname: String,
    val status: String,
    val confirmedAt: String,
    val eliminatedAt: String?,
    val reentryCount: Int,
    val addonCount: Int,
    val bountyCount: Int
)
