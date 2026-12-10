package com.royal.pokerclub.data.repository

import com.royal.pokerclub.data.SupabaseClientProvider
import com.royal.pokerclub.data.model.CompletedTournamentDto
import com.royal.pokerclub.data.model.PlayerStatsProfileDto
import com.royal.pokerclub.data.model.TournamentResultStatsDto
import com.royal.pokerclub.domain.model.PlayerPerformance
import com.royal.pokerclub.domain.model.PlayerTournamentResult
import com.royal.pokerclub.domain.repository.PlayerStatsRepository
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class SupabasePlayerStatsRepository : PlayerStatsRepository {
    private val client get() = SupabaseClientProvider.client

    override suspend fun getPlayerPerformances(): List<PlayerPerformance> {
        val tournaments = client.from("tournaments").select(columns = Columns.list("id", "title", "start_time")) {
            filter { eq("status", "completed") }
        }.decodeList<CompletedTournamentDto>()
        if (tournaments.isEmpty()) return emptyList()
        val tournamentIds = tournaments.map { it.id }
        val results = client.from("tournament_results").select(columns = Columns.list("tournament_id", "player_id", "place", "points", "bounty_count", "published_at")) {
            filter { isIn("tournament_id", tournamentIds) }
        }.decodeList<TournamentResultStatsDto>().filter { it.publishedAt != null }
        if (results.isEmpty()) return emptyList()
        val profiles = client.from("profiles").select(columns = Columns.list("id", "nickname", "avatar_url")) {
            filter { isIn("id", results.map { it.playerId }.distinct()) }
        }.decodeList<PlayerStatsProfileDto>()
        val profilesById = profiles.associateBy { it.id }
        val tournamentsById = tournaments.associateBy { it.id }
        val grouped = results.groupBy { it.playerId }.map { (userId, playerResults) ->
            val profile = profilesById[userId]
            val history = playerResults.mapNotNull { result ->
                tournamentsById[result.tournamentId]?.let { tournament ->
                    PlayerTournamentResult(tournament.id, tournament.title, tournament.startTime, result.place, result.points, result.bountyCount)
                }
            }.sortedByDescending { it.startTime }
            PlayerPerformance(
                userId = userId,
                nickname = profile?.nickname?.takeIf { it.isNotBlank() } ?: "Игрок",
                avatarPath = profile?.avatarUrl,
                ratingPosition = 0,
                points = playerResults.sumOf { it.points },
                wins = playerResults.count { it.place == 1 },
                bountyCount = playerResults.mapNotNull { it.bountyCount }.takeIf { known -> known.size == playerResults.size }?.sum(),
                tournamentsPlayed = history.map { it.tournamentId }.distinct().size,
                history = history
            )
        }.sortedWith(compareByDescending<PlayerPerformance> { it.points }.thenBy { it.nickname.lowercase() })
        var previousPoints: Int? = null
        var currentRank = 0
        return grouped.mapIndexed { index, player ->
            if (previousPoints != player.points) currentRank = index + 1
            previousPoints = player.points
            player.copy(ratingPosition = currentRank)
        }
    }
}
