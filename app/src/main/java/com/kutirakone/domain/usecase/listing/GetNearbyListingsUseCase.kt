package com.kutirakone.domain.usecase.listing

import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.repository.ListingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNearbyListingsUseCase @Inject constructor(
    private val repository: ListingRepository
) {
    operator fun invoke(userGeoPoint: GeoPoint, radiusKm: Double): Flow<List<FabricListing>> {
        return repository.getNearbyListings(userGeoPoint, radiusKm)
    }
}
