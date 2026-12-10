package com.royal.pokerclub.domain.repository

import com.royal.pokerclub.domain.model.TournamentResultRecord
import com.royal.pokerclub.domain.model.User

interface TournamentResultsRepository {
    suspend fun getPlayers(): List<User>
    suspend fun getResults(tournamentId: String): List<TournamentResultRecord>
    suspend fun saveResult(id: String?, tournamentId: String, playerId: String, place: Int?, points: Int, prizeDescription: String?, bountyCount: Int?, published: Boolean)
    suspend fun deleteResult(id: String)
}
