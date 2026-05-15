package com.kutirakone.data.repository
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.gson.Gson
import com.kutirakone.data.local.room.ListingDao
import com.kutirakone.data.local.room.PendingUploadDao
import com.kutirakone.data.local.room.entity.PendingUploadEntity
import com.kutirakone.data.local.room.entity.toDomain
import com.kutirakone.data.remote.firestore.FirestoreListingDataSource
import com.kutirakone.data.remote.firestore.FirestorePagingSource
import com.kutirakone.data.remote.firestore.dto.ListingDto
import com.kutirakone.data.remote.firestore.dto.toDomain
import com.kutirakone.data.remote.firestore.dto.toDto
import com.kutirakone.data.worker.PendingUploadWorker
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.repository.ListingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ListingRepositoryImpl @Inject constructor(
    private val firestoreDataSource: FirestoreListingDataSource,
    private val listingDao: ListingDao,
    private val pendingUploadDao: PendingUploadDao,
    private val firestore: FirebaseFirestore,
    private val workManager: WorkManager,
    private val gson: Gson
) : ListingRepository {
    override suspend fun uploadListing(listing: FabricListing) {
        val dto = listing.toDto()
        val pending = PendingUploadEntity(serializedListing = gson.toJson(dto), imageUrisJson = gson.toJson(listing.photos))
        pendingUploadDao.insert(pending)
        val request = OneTimeWorkRequestBuilder<PendingUploadWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()).build()
        workManager.enqueue(request)
    }
    override fun searchListings(query: String?, materialTypes: Set<String>, radiusKm: Int?, userGeoPoint: GeoPoint?): Flow<PagingData<FabricListing>> {
        var baseQuery: Query = firestore.collection("listings").orderBy("createdAtMillis", Query.Direction.DESCENDING)
        if (materialTypes.isNotEmpty()) baseQuery = baseQuery.whereIn("materialType", materialTypes.toList())
        return Pager(config = PagingConfig(pageSize = 20), pagingSourceFactory = { FirestorePagingSource(baseQuery, filterActive = true) })
            .flow.map { data -> data.map { it.toDomain() } }
    }
    override fun getNearbyListings(loc: GeoPoint, rad: Double): Flow<List<FabricListing>> =
        firestoreDataSource.getNearbyListings(loc, rad).map { dtos -> dtos.map { it.toDomain() } }
    
    override suspend fun getListingById(id: String): FabricListing? {
        val cached = listingDao.getListingById(id)
        if (cached != null) return cached.toDomain()
        val doc = firestore.collection("listings").document(id).get().await()
        return doc.toObject(ListingDto::class.java)?.toDomain()
    }
    override suspend fun deleteListing(id: String) { firestore.collection("listings").document(id).delete().await() }
    override fun getUserListings(userId: String): Flow<List<FabricListing>> = kotlinx.coroutines.flow.emptyFlow()
}
