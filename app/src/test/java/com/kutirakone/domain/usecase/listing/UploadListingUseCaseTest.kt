package com.kutirakone.domain.usecase.listing

import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.domain.repository.ListingRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

class UploadListingUseCaseTest {
    private lateinit var repository: ListingRepository
    private lateinit var useCase: UploadListingUseCase

    @BeforeEach
    fun setup() {
        repository = mockk(relaxed = true)
        useCase = UploadListingUseCase(repository)
    }

    private fun createListing(photos: List<String> = listOf("url"), lengthMeters: Double = 1.0) = FabricListing(
        id = "1", sellerId = "s1", sellerName = "name", sellerAvatarUrl = null,
        photos = photos, materialType = MaterialType.COTTON, lengthMeters = lengthMeters,
        widthMeters = null, color = "Red", description = null, price = null,
        isSwapAllowed = true, isFreeGiveaway = false, location = GeoPoint(0.0, 0.0),
        city = "City", geoHash = "hash", createdAt = Instant.now(), isActive = true, distanceKm = null
    )

    @Test
    fun "when photos empty, throws NoPhoto"() = runTest {
        val exception = assertThrows(ValidationException.NoPhoto::class.java) {
            runTest { useCase(createListing(photos = emptyList())) }
        }
        assertEquals("At least one photo is required.", exception.message)
    }

    @Test
    fun "when length <= 0, throws InvalidSize"() = runTest {
        val exception = assertThrows(ValidationException.InvalidSize::class.java) {
            runTest { useCase(createListing(lengthMeters = 0.0)) }
        }
        assertEquals("Length must be greater than 0.", exception.message)
    }

    @Test
    fun "when valid listing, delegates to repository"() = runTest {
        val listing = createListing()
        useCase(listing)
        coVerify(exactly = 1) { repository.uploadListing(listing) }
    }
}
