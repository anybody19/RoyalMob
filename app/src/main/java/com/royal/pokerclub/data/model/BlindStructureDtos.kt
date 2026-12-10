package com.royal.pokerclub.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BlindStructureDto(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerialName("level_duration") val levelDuration: Int
)

@Serializable
data class BlindStructureWriteDto(
    val name: String,
    val description: String? = null,
    @SerialName("level_duration") val levelDuration: Int
)

@Serializable
data class BlindLevelDto(
    val id: String,
    @SerialName("level_number") val levelNumber: Int,
    @SerialName("duration_minutes") val durationMinutes: Int,
    @SerialName("small_blind") val smallBlind: Int,
    @SerialName("big_blind") val bigBlind: Int,
    val ante: Int,
    @SerialName("is_break") val isBreak: Boolean
)

@Serializable
data class BlindLevelWriteDto(
    @SerialName("structure_id") val structureId: String,
    @SerialName("level_number") val levelNumber: Int,
    @SerialName("duration_minutes") val durationMinutes: Int,
    @SerialName("small_blind") val smallBlind: Int,
    @SerialName("big_blind") val bigBlind: Int,
    val ante: Int,
    @SerialName("is_break") val isBreak: Boolean
)
