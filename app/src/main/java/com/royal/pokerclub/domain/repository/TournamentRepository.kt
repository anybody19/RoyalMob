package com.royal.pokerclub.domain.repository

import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.TournamentDraft
import com.royal.pokerclub.domain.model.TournamentRegistration
import com.royal.pokerclub.domain.model.TournamentParticipant
import com.royal.pokerclub.domain.model.User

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

    suspend fun getTournamentParticipantRecords(tournamentId: String): List<TournamentParticipant>

    suspend fun getPlayers(): List<User>

    suspend fun getRegisteredPlayers(tournamentId: String): List<User>

    suspend fun confirmTournamentParticipant(tournamentId: String, playerId: String)

    suspend fun recordTournamentReentry(tournamentId: String, playerId: String)

    suspend fun recordTournamentAddon(tournamentId: String, playerId: String)

    suspend fun recordTournamentBounty(tournamentId: String, playerId: String)

    suspend fun setTournamentParticipantEliminated(tournamentId: String, playerId: String, eliminated: Boolean)
}
