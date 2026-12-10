package com.royal.pokerclub.domain.model

data class BlindStructure(
    val id: String,
    val name: String,
    val description: String?,
    val levelDuration: Int,
    val levels: List<BlindLevel>
)

data class BlindLevel(
    val id: String,
    val levelNumber: Int,
    val durationMinutes: Int,
    val smallBlind: Int,
    val bigBlind: Int,
    val ante: Int,
    val isBreak: Boolean
)

data class BlindLevelDraft(
    val levelNumber: Int,
    val durationMinutes: Int,
    val smallBlind: Int,
    val bigBlind: Int,
    val ante: Int,
    val isBreak: Boolean
)
