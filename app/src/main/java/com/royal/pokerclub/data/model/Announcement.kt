package com.royal.pokerclub.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnnouncementDto(
    val id: String,
    val title: String,
    val content: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("is_published") val isPublished: Boolean
)

@Serializable
data class AnnouncementWriteDto(
    val title: String,
    val content: String,
    @SerialName("is_published") val isPublished: Boolean
)