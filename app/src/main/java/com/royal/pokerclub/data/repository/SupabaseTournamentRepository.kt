package com.royal.pokerclub.data.repository

import com.royal.pokerclub.data.SupabaseClientProvider
import com.royal.pokerclub.data.model.TournamentDto
import com.royal.pokerclub.data.model.TournamentWriteDto
import com.royal.pokerclub.data.model.TournamentParticipantProfileDto
import com.royal.pokerclub.data.model.TournamentParticipantDto
import com.royal.pokerclub.data.model.TournamentRegistration as TournamentRegistrationDto
import com.royal.pokerclub.domain.model.TournamentRegistration
import com.royal.pokerclub.domain.model.TournamentParticipant
import com.royal.pokerclub.domain.model.Tournament
import com.royal.pokerclub.domain.model.TournamentDraft
import com.royal.pokerclub.domain.repository.TournamentRepository
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabaseTournamentRepository : TournamentRepository {
    private val client get() = SupabaseClientProvider.client

    override suspend fun getTournaments(): List<Tournament> = client
        .from("tournaments")
        .select()
        .decodeList<TournamentDto>()
        .map { it.toDomain() }

    override suspend fun createTournament(tournament: TournamentDraft) {
        client.from("tournaments").insert(tournament.toWriteDto())
    }

    override suspend fun updateTournament(id: String, tournament: TournamentDraft) {
        client.from("tournaments").update(tournament.toWriteDto()) {
            filter { eq("id", id) }
        }
    }

    override suspend fun updateTournamentStatus(id: String, status: String) {
        client.from("tournaments").update(mapOf("status" to status)) {
            filter { eq("id", id) }
        }
    }

    override suspend fun deleteTournament(id: String) {
        client.from("tournaments").delete {
            filter { eq("id", id) }
        }
    }

    override suspend fun getCurrentUserRegistrations(): List<TournamentRegistration> {
        val userId = SupabaseClientProvider.client.auth.currentUserOrNull()?.id
            ?: return emptyList()
        return client.from("registrations").select {
            filter {
                eq("player_id", userId)
                eq("status", "registered")
            }
        }.decodeList<TournamentRegistrationDto>().map {
            TournamentRegistration(it.id, it.tournamentId, it.userId, it.status)
        }
    }

    override suspend fun registerForTournament(tournamentId: String) {
        client.postgrest.rpc("register_for_tournament", buildJsonObject { put("p_tournament_id", tournamentId) })
    }

    override suspend fun cancelTournamentRegistration(tournamentId: String) {
        client.postgrest.rpc("cancel_tournament_registration", buildJsonObject { put("p_tournament_id", tournamentId) })
    }

    override suspend fun getTournamentParticipants(tournamentId: String): List<String> {
        val registrations = client.from("registrations").select {
            filter {
                eq("tournament_id", tournamentId)
                eq("status", "registered")
            }
        }.decodeList<TournamentRegistrationDto>()
        val playerIds = registrations.map { it.userId }.distinct()
        if (playerIds.isEmpty()) return emptyList()
        val profiles = client.from("profiles").select {
            filter { isIn("id", playerIds) }
        }.decodeList<TournamentParticipantProfileDto>()
        val nicknames = profiles.associate { it.id to it.nickname.orEmpty() }
        return registrations.map { nicknames[it.userId] ?: "Участник" }
    }

    override suspend fun getTournamentParticipantRecords(tournamentId: String): List<TournamentParticipant> {
        val rows = client.from("tournament_participants").select {
            filter { eq("tournament_id", tournamentId) }
        }.decodeList<TournamentParticipantDto>()
        if (rows.isEmpty()) return emptyList()
        val profiles = client.from("profiles").select {
            filter { isIn("id", rows.map { it.playerId }.distinct()) }
        }.decodeList<TournamentParticipantProfileDto>()
        val names = profiles.associate { it.id to it.nickname.orEmpty() }
        return rows.map { row ->
            TournamentParticipant(row.id, row.tournamentId, row.playerId, names[row.playerId] ?: "Участник", row.status, row.confirmedAt, row.eliminatedAt, row.reentryCount, row.addonCount, row.bountyCount)
        }
    }

    override suspend fun getPlayers(): List<com.royal.pokerclub.domain.model.User> =
        client.from("profiles").select().decodeList<TournamentParticipantProfileDto>()
            .filter { it.role.equals("player", true) }
            .map { com.royal.pokerclub.domain.model.User(it.id, it.nickname.orEmpty(), null, "player") }

    override suspend fun getRegisteredPlayers(tournamentId: String): List<com.royal.pokerclub.domain.model.User> {
        val playerIds = client.from("registrations").select {
            filter {
                eq("tournament_id", tournamentId)
                eq("status", "registered")
            }
        }.decodeList<TournamentRegistrationDto>().map { it.userId }.distinct()
        if (playerIds.isEmpty()) return emptyList()
        return client.from("profiles").select {
            filter { isIn("id", playerIds) }
        }.decodeList<TournamentParticipantProfileDto>()
            .filter { it.role.equals("player", true) }
            .map { com.royal.pokerclub.domain.model.User(it.id, it.nickname.orEmpty(), null, "player") }
    }

    override suspend fun confirmTournamentParticipant(tournamentId: String, playerId: String) {
        participantRpc("admin_confirm_tournament_participant", tournamentId, playerId)
    }

    override suspend fun recordTournamentReentry(tournamentId: String, playerId: String) {
        participantRpc("admin_record_tournament_reentry", tournamentId, playerId)
    }

    override suspend fun recordTournamentAddon(tournamentId: String, playerId: String) {
        participantRpc("admin_record_tournament_addon", tournamentId, playerId)
    }

    override suspend fun recordTournamentBounty(tournamentId: String, playerId: String) {
        participantRpc("admin_record_tournament_bounty", tournamentId, playerId)
    }

    override suspend fun setTournamentParticipantEliminated(tournamentId: String, playerId: String, eliminated: Boolean) {
        client.postgrest.rpc("admin_set_tournament_participant_eliminated", buildJsonObject {
            put("p_tournament_id", tournamentId)
            put("p_player_id", playerId)
            put("p_eliminated", eliminated)
        })
    }

    private suspend fun participantRpc(function: String, tournamentId: String, playerId: String) {
        client.postgrest.rpc(function, buildJsonObject {
            put("p_tournament_id", tournamentId)
            put("p_player_id", playerId)
        })
    }

    private fun TournamentDto.toDomain() = Tournament(
        id = id,
        title = title,
        description = description,
        tournamentType = tournamentType,
        startTime = startTime,
        maxPlayers = maxPlayers,
        entryFee = entryFee,
        startingStack = startingStack,
        lateRegistrationEnd = lateRegistrationEnd,
        reentryAllowed = reentryAllowed,
        reentryFee = reentryFee,
        reentryStack = reentryStack,
        maxReentries = maxReentries ?: 0,
        addonAllowed = addonAllowed,
        addonFee = addonFee,
        addonStack = addonStack,
        status = status,
        blindStructureId = blindStructureId
    )

    private fun TournamentDraft.toWriteDto() = TournamentWriteDto(
        title = title,
        description = description,
        tournamentType = tournamentType,
        startTime = startTime,
        maxPlayers = maxPlayers,
        entryFee = entryFee,
        startingStack = startingStack,
        lateRegistrationEnd = lateRegistrationEnd,
        reentryAllowed = reentryAllowed,
        reentryFee = reentryFee,
        reentryStack = reentryStack,
        maxReentries = maxReentries ?: 0,
        addonAllowed = addonAllowed,
        addonFee = addonFee,
        addonStack = addonStack,
        status = status,
        blindStructureId = blindStructureId
    )
}
