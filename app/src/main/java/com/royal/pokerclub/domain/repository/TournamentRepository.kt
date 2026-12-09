package com.royal.pokerclub.domain.repository

import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.TournamentDraft
import com.royal.pokerclub.domain.model.TournamentRegistration

interface TournamentRepository {
    suspend fun getTournaments(): List<Tournament>

    suspend fun createTournament(tournament: TournamentDraft)

    suspend fun updateTournament(id: String, tournament: TournamentDraft)

    suspend fun updateTournamentStatus(id: String, status: String)

    suspend fun deleteTournament(id: String)

    suspend fun getCurrentUserRegistrations(): List<TournamentRegistration>

    suspend fun registerForTournament(tournamentId: String)

    suspend fun cancelTournamentRegistration(tournamentId: String)

    suspend fun getTournamentParticipants(tournamentId: String): List<String>
}
