package com.royal.pokerclub.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TournamentParticipantDto(
    val id: String,
    @SerialName("tournament_id") val tournamentId: String,
    @SerialName("player_id") val playerId: String,
    @SerialName("registration_id") val registrationId: String? = null,
    val status: String,
    @SerialName("confirmed_at") val confirmedAt: String,
    @SerialName("eliminated_at") val eliminatedAt: String? = null,
    @SerialName("reentry_count") val reentryCount: Int,
    @SerialName("addon_count") val addonCount: Int,
    @SerialName("bounty_count") val bountyCount: Int
)
