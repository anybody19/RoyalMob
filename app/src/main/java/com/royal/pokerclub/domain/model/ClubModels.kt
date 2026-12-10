package com.royal.pokerclub.domain.model

data class User(
    val id: String,
    val nickname: String,
    val avatarPath: String? = null,
    val role: String? = null
)

data class Tournament(
    val id: String,
    val title: String,
    val description: String?,
    val tournamentType: String?,
    val startTime: String,
    val maxPlayers: Int,
    val entryFee: Long,
    val startingStack: Long,
    val lateRegistrationEnd: String?,
    val reentryAllowed: Boolean,
    val reentryFee: Long?,
    val reentryStack: Long?,
    val maxReentries: Int?,
    val addonAllowed: Boolean,
    val addonFee: Long?,
    val addonStack: Long?,
    val status: String,
    val blindStructureId: String? = null
)

data class TournamentDraft(
    val title: String,
    val description: String?,
    val tournamentType: String,
    val startTime: String,
    val maxPlayers: Int,
    val entryFee: Long,
    val startingStack: Long,
    val lateRegistrationEnd: String?,
    val reentryAllowed: Boolean,
    val reentryFee: Long?,
    val reentryStack: Long?,
    val maxReentries: Int?,
    val addonAllowed: Boolean,
    val addonFee: Long?,
    val addonStack: Long?,
    val status: String,
    val blindStructureId: String? = null
)

data class TournamentRegistration(
    val id: String,
    val tournamentId: String,
    val userId: String,
    val status: String
)

data class TournamentResult(
    val tournamentId: String,
    val userId: String,
    val place: Int,
    val points: Int,
    val prize: Long = 0
)

data class PlayerStats(
    val userId: String,
    val points: Int = 0,
    val wins: Int = 0,
    val tournamentsPlayed: Int = 0,
    val ratingPosition: Int? = null
)

data class Announcement(
    val id: String,
    val title: String,
    val message: String,
    val publishedAt: String,
    val isPinned: Boolean = false,
    val isPublished: Boolean = true
)
