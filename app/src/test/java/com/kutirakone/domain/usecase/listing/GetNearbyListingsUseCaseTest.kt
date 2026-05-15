package com.kutirakone.domain.usecase.listing

import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.repository.ListingRepository
import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetNearbyListingsUseCaseTest {
    private lateinit var repository: ListingRepository
    private lateinit var useCase: GetNearbyListingsUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = GetNearbyListingsUseCase(repository)
    }

    @Test
    fun "delegates get nearby to repository"() = runTest {
        val point = GeoPoint(10.0, 20.0)
        every { repository.getNearbyListings(point, 5.0) } returns flowOf(emptyList())

        useCase(point, 5.0).test {
            assertTrue(awaitItem().isEmpty())
            awaitComplete()
        }
    }
}
