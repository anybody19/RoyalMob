package com.royal.pokerclub.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TournamentRegistration(
    val id: String,
    @SerialName("tournament_id")
    val tournamentId: String,
    @SerialName("player_id")
    val userId: String,
    @SerialName("registered_at")
    val registeredAt: String,
    val status: String
)

@Serializable
data class TournamentParticipantProfileDto(
    val id: String,
    val nickname: String? = null,
    val role: String? = null
)
