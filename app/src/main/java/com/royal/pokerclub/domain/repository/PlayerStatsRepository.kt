package com.royal.pokerclub.domain.repository

import com.royal.pokerclub.domain.model.PlayerPerformance

interface PlayerStatsRepository {
    suspend fun getPlayerPerformances(): List<PlayerPerformance>
}