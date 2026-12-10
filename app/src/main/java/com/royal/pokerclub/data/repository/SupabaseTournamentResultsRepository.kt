package com.royal.pokerclub.data.repository

import com.royal.pokerclub.data.SupabaseClientProvider
import com.royal.pokerclub.data.model.PlayerStatsProfileDto
import com.royal.pokerclub.data.model.TournamentResultAdminDto
import com.royal.pokerclub.data.model.TournamentResultWriteDto
import com.royal.pokerclub.domain.model.TournamentResultRecord
import com.royal.pokerclub.domain.model.User
import com.royal.pokerclub.domain.repository.TournamentResultsRepository
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import java.time.Instant

class SupabaseTournamentResultsRepository : TournamentResultsRepository {
    private val client get() = SupabaseClientProvider.client

    override suspend fun getPlayers(): List<User> = client.from("profiles")
        .select(columns = Columns.list("id", "nickname", "avatar_url"))
        .decodeList<PlayerStatsProfileDto>()
        .map { User(it.id, it.nickname.orEmpty(), it.avatarUrl) }
        .sortedBy { it.nickname.lowercase() }

    override suspend fun getResults(tournamentId: String): List<TournamentResultRecord> {
        val results = client.from("tournament_results").select {
            filter { eq("tournament_id", tournamentId) }
        }.decodeList<TournamentResultAdminDto>()
        val players = getPlayers().associateBy { it.id }
        return results.map { result ->
            TournamentResultRecord(result.id, result.tournamentId, result.playerId, players[result.playerId]?.nickname ?: "Игрок", result.place, result.points, result.prizeDescription, result.bountyCount, result.publishedAt)
        }.sortedWith(compareBy<TournamentResultRecord> { it.place ?: Int.MAX_VALUE }.thenBy { it.nickname.lowercase() })
    }

    override suspend fun saveResult(id: String?, tournamentId: String, playerId: String, place: Int?, points: Int, prizeDescription: String?, bountyCount: Int?, published: Boolean) {
        require(place == null || place > 0)
        require(points >= 0)
        require(bountyCount == null || bountyCount >= 0)
        val value = TournamentResultWriteDto(tournamentId, playerId, place, points, prizeDescription?.trim()?.ifBlank { null }, bountyCount, if (published) Instant.now().toString() else null)
        if (id == null) client.from("tournament_results").insert(value)
        else client.from("tournament_results").update(value) { filter { eq("id", id) } }
    }

    override suspend fun deleteResult(id: String) {
        client.from("tournament_results").delete { filter { eq("id", id) } }
    }
}
