package com.royal.pokerclub.data.model

data class TournamentResult(
    val id: String,
    val tournamentId: String,
    val userId: String,
    val place: Int,
    val points: Int,
    val prize: Long = 0
)
