package com.kutirakone.domain.repository

import com.kutirakone.domain.model.CraftIdea
import com.kutirakone.domain.model.FabricClassification

interface AIRepository {
    suspend fun classifyFabricImage(imageBytes: ByteArray): FabricClassification
    suspend fun getCraftIdeas(prompt: String): List<CraftIdea>
}
