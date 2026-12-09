package com.royal.pokerclub.data.model

data class Announcement(
    val id: String,
    val title: String,
    val message: String,
    val publishedAt: String,
    val isPinned: Boolean = false
)
