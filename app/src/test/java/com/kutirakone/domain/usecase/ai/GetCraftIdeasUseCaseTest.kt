package com.kutirakone.domain.usecase.ai

import com.kutirakone.domain.model.CraftIdea
import com.kutirakone.domain.model.Difficulty
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.domain.repository.AIRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

class GetCraftIdeasUseCaseTest {
    private lateinit var repository: AIRepository
    private lateinit var useCase: GetCraftIdeasUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = GetCraftIdeasUseCase(repository)
    }

    @Test
    fun "builds correct prompt and delegates to repository"() = runTest {
        val idea = CraftIdea("1", "Title", "Desc", emptyList(), Difficulty.BEGINNER, 30, "Prompt")
        coEvery { repository.getCraftIdeas(any()) } returns listOf(idea)

        val listing = FabricListing(
            id = "1", sellerId = "s1", sellerName = "name", sellerAvatarUrl = null,
            photos = listOf("url"), materialType = MaterialType.SILK, lengthMeters = 2.0,
            widthMeters = 1.5, color = "Blue", description = "Test", price = null,
            isSwapAllowed = true, isFreeGiveaway = false, location = GeoPoint(0.0, 0.0),
            city = "City", geoHash = "hash", createdAt = Instant.now(), isActive = true, distanceKm = null
        )

        val result = useCase(listing)
        assertEquals(1, result.size)
        assertEquals(idea, result[0])
    }
}
