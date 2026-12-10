package com.royal.pokerclub.data.repository

import com.royal.pokerclub.data.SupabaseClientProvider
import com.royal.pokerclub.data.model.BlindLevelDto
import com.royal.pokerclub.data.model.BlindLevelWriteDto
import com.royal.pokerclub.data.model.BlindStructureDto
import com.royal.pokerclub.data.model.BlindStructureWriteDto
import com.royal.pokerclub.domain.model.BlindLevel
import com.royal.pokerclub.domain.model.BlindLevelDraft
import com.royal.pokerclub.domain.model.BlindStructure
import com.royal.pokerclub.domain.repository.BlindStructureRepository
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID

class SupabaseBlindStructureRepository : BlindStructureRepository {
    private val client get() = SupabaseClientProvider.client

    override suspend fun getStructures(): List<BlindStructure> {
        val structures = client.from("blind_structures").select().decodeList<BlindStructureDto>()
        return structures.map { structure ->
            val levels = client.from("blind_levels").select {
                filter { eq("structure_id", structure.id) }
            }.decodeList<BlindLevelDto>().sortedBy { it.levelNumber }.map {
                BlindLevel(it.id, it.levelNumber, it.durationMinutes, it.smallBlind, it.bigBlind, it.ante, it.isBreak)
            }
            BlindStructure(structure.id, structure.name, structure.description, structure.levelDuration, levels)
        }.sortedBy { it.name.lowercase() }
    }

    override suspend fun saveStructure(id: String?, name: String, description: String?, levelDuration: Int, levels: List<BlindLevelDraft>): BlindStructure {
        require(name.isNotBlank())
        require(levelDuration > 0)
        require(levels.isNotEmpty())
        require(levels.all { it.levelNumber > 0 && it.durationMinutes > 0 && it.smallBlind >= 0 && it.bigBlind > 0 && it.ante >= 0 })
        val structureId = id ?: UUID.randomUUID().toString()
        client.postgrest.rpc("save_blind_structure", buildJsonObject {
            put("p_structure_id", structureId)
            put("p_name", name.trim())
            put("p_description", description?.trim()?.ifBlank { null })
            put("p_level_duration", levelDuration)
            put("p_levels", buildJsonArray {
                levels.sortedBy { it.levelNumber }.forEach { level ->
                    add(buildJsonObject {
                        put("level_number", level.levelNumber)
                        put("duration_minutes", level.durationMinutes)
                        put("small_blind", level.smallBlind)
                        put("big_blind", level.bigBlind)
                        put("ante", level.ante)
                        put("is_break", level.isBreak)
                    })
                }
            })
        })
        return getStructures().first { it.id == structureId }
    }

    override suspend fun duplicateStructure(id: String, name: String): BlindStructure {
        require(name.isNotBlank())
        val source = getStructures().first { it.id == id }
        return saveStructure(null, name, source.description, source.levelDuration, source.levels.mapIndexed { index, level ->
            BlindLevelDraft(index + 1, level.durationMinutes, level.smallBlind, level.bigBlind, level.ante, level.isBreak)
        })
    }

    override suspend fun deleteStructure(id: String) {
        client.from("blind_structures").delete { filter { eq("id", id) } }
    }

}
