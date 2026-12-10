package com.royal.pokerclub.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TournamentResultAdminDto(
    val id: String,
    @SerialName("tournament_id") val tournamentId: String,
    @SerialName("player_id") val playerId: String,
    val place: Int? = null,
    val points: Int = 0,
    @SerialName("prize_description") val prizeDescription: String? = null,
    @SerialName("bounty_count") val bountyCount: Int? = null,
    @SerialName("published_at") val publishedAt: String? = null
)

@Serializable
data class TournamentResultWriteDto(
    @SerialName("tournament_id") val tournamentId: String,
    @SerialName("player_id") val playerId: String,
    val place: Int?,
    val points: Int,
    @SerialName("prize_description") val prizeDescription: String?,
    @SerialName("bounty_count") val bountyCount: Int?,
    @SerialName("published_at") val publishedAt: String?
)
