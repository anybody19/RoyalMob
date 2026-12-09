package com.royal.pokerclub.data.model

data class User(
    val id: String,
    val nickname: String,
    val avatarUrl: String? = null,
    val createdAt: String? = null
)
