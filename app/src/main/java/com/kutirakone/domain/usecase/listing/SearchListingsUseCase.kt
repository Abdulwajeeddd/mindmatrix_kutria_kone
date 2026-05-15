package com.kutirakone.domain.usecase.listing

import androidx.paging.PagingData
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.domain.repository.ListingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

enum class SortOption {
    DISTANCE, NEWEST, PRICE_LOW_TO_HIGH
}

data class SearchParams(
    val query: String?,
    val materialTypes: Set<MaterialType>,
    val maxRadiusKm: Int?,
    val sortBy: SortOption,
    val userGeoPoint: GeoPoint? = null
)

class SearchListingsUseCase @Inject constructor(
    private val repository: ListingRepository
) {
    operator fun invoke(params: SearchParams): Flow<PagingData<FabricListing>> {
        return repository.searchListings(
            query = params.query,
            materialTypes = params.materialTypes.map { it.name }.toSet(),
            radiusKm = params.maxRadiusKm,
            userGeoPoint = params.userGeoPoint
        )
    }
}
