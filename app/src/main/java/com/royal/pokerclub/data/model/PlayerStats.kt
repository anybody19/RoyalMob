package com.royal.pokerclub.data.model

data class PlayerStats(
    val userId: String,
    val points: Int = 0,
    val wins: Int = 0,
    val tournamentsPlayed: Int = 0,
    val ratingPosition: Int? = null
)
