package com.royal.pokerclub.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CompletedTournamentDto(
    val id: String,
    val title: String,
    @SerialName("start_time") val startTime: String
)

@Serializable
data class TournamentResultStatsDto(
    @SerialName("tournament_id") val tournamentId: String,
    @SerialName("player_id") val playerId: String,
    val place: Int? = null,
    val points: Int = 0,
    @SerialName("bounty_count") val bountyCount: Int? = null,
    @SerialName("published_at") val publishedAt: String? = null
)

@Serializable
data class PlayerStatsProfileDto(
    val id: String,
    val nickname: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null
)
