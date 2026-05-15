package com.kutirakone.domain.repository

import androidx.paging.PagingData
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import kotlinx.coroutines.flow.Flow

interface ListingRepository {
    suspend fun uploadListing(listing: FabricListing)
    fun searchListings(
        query: String?,
        materialTypes: Set<String>,
        radiusKm: Int?,
        userGeoPoint: GeoPoint?
    ): Flow<PagingData<FabricListing>>
    fun getNearbyListings(userGeoPoint: GeoPoint, radiusKm: Double): Flow<List<FabricListing>>
    suspend fun getListingById(id: String): FabricListing?
    suspend fun deleteListing(id: String)
    fun getUserListings(userId: String): Flow<List<FabricListing>>
}
