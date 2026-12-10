package com.royal.pokerclub.domain.repository

import com.royal.pokerclub.domain.model.BlindLevelDraft
import com.royal.pokerclub.domain.model.BlindStructure

interface BlindStructureRepository {
    suspend fun getStructures(): List<BlindStructure>
    suspend fun saveStructure(id: String?, name: String, description: String?, levelDuration: Int, levels: List<BlindLevelDraft>): BlindStructure
    suspend fun duplicateStructure(id: String, name: String): BlindStructure
    suspend fun deleteStructure(id: String)
}
