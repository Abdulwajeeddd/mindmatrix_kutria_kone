package com.kutirakone.domain.usecase.ai

import com.kutirakone.domain.model.CraftIdea
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.repository.AIRepository
import javax.inject.Inject

class GetCraftIdeasUseCase @Inject constructor(
    private val repository: AIRepository
) {
    suspend operator fun invoke(listing: FabricListing): List<CraftIdea> {
        val sizeStr = if (listing.widthMeters != null) "${listing.lengthMeters}m x ${listing.widthMeters}m" else "${listing.lengthMeters}m length"
        val prompt = "Provide craft ideas using a ${listing.color} ${listing.materialType.name.lowercase()} fabric of size $sizeStr. Description: ${listing.description ?: "None"}"
        return repository.getCraftIdeas(prompt)
    }
}
