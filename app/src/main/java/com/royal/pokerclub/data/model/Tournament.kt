package com.royal.pokerclub.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TournamentDto(
    val id: String,
    val title: String,
    val description: String? = null,
    @SerialName("tournament_type") val tournamentType: String? = null,
    @SerialName("start_time") val startTime: String,
    @SerialName("max_players") val maxPlayers: Int,
    @SerialName("entry_fee") val entryFee: Long,
    @SerialName("starting_stack") val startingStack: Long,
    @SerialName("late_registration_end") val lateRegistrationEnd: String? = null,
    @SerialName("reentry_allowed") val reentryAllowed: Boolean,
    @SerialName("reentry_fee") val reentryFee: Long? = null,
    @SerialName("reentry_stack") val reentryStack: Long? = null,
    @SerialName("max_reentries") val maxReentries: Int? = null,
    @SerialName("addon_allowed") val addonAllowed: Boolean,
    @SerialName("addon_fee") val addonFee: Long? = null,
    @SerialName("addon_stack") val addonStack: Long? = null,
    @SerialName("blind_structure_id") val blindStructureId: String? = null,
    val status: String
)

@Serializable
data class TournamentWriteDto(
    val title: String,
    val description: String? = null,
    @SerialName("tournament_type") val tournamentType: String,
    @SerialName("start_time") val startTime: String,
    @SerialName("max_players") val maxPlayers: Int,
    @SerialName("entry_fee") val entryFee: Long,
    @SerialName("starting_stack") val startingStack: Long,
    @SerialName("late_registration_end") val lateRegistrationEnd: String? = null,
    @SerialName("reentry_allowed") val reentryAllowed: Boolean,
    @SerialName("reentry_fee") val reentryFee: Long? = null,
    @SerialName("reentry_stack") val reentryStack: Long? = null,
    @SerialName("max_reentries") val maxReentries: Int? = null,
    @SerialName("addon_allowed") val addonAllowed: Boolean,
    @SerialName("addon_fee") val addonFee: Long? = null,
    @SerialName("addon_stack") val addonStack: Long? = null,
    @SerialName("blind_structure_id") val blindStructureId: String? = null,
    val status: String
)
