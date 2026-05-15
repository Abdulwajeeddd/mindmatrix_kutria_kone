package com.kutirakone.domain.usecase.listing

import androidx.paging.PagingData
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.domain.repository.ListingRepository
import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SearchListingsUseCaseTest {
    private lateinit var repository: ListingRepository
    private lateinit var useCase: SearchListingsUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = SearchListingsUseCase(repository)
    }

    @Test
    fun "delegates search to repository with correct mapped arguments"() = runTest {
        val pagingData = PagingData.empty<FabricListing>()
        every { repository.searchListings("query", setOf("SILK"), 10, null) } returns flowOf(pagingData)

        val params = SearchParams(
            query = "query",
            materialTypes = setOf(MaterialType.SILK),
            maxRadiusKm = 10,
            sortBy = SortOption.NEWEST
        )

        useCase(params).test {
            assertEquals(pagingData, awaitItem())
            awaitComplete()
        }
    }
}
