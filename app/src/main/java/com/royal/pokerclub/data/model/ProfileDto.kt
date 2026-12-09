package com.royal.pokerclub.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String,
    val nickname: String? = null,
    val role: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null
)

