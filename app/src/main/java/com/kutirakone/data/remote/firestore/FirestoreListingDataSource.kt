package com.kutirakone.data.remote.firestore

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.DocumentChange
import com.kutirakone.data.remote.firestore.dto.ListingDto
import com.kutirakone.domain.model.GeoPoint
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/*
 * Firebase Security Rules:
 *
 * rules_version = '2';
 * service cloud.firestore {
 *   match /databases/{database}/documents {
 *     match /listings/{listingId} {
 *       // Anyone can read active listings
 *       allow read: if resource == null || resource.data.isActive == true;
 *       
 *       // Only authenticated owner can write their listing
 *       allow create: if request.auth != null && request.resource.data.sellerId == request.auth.uid;
 *       
 *       // Users cannot modify another user's listing
 *       allow update, delete: if request.auth != null && resource.data.sellerId == request.auth.uid;
 *     }
 *   }
 * }
 */

class FirestoreListingDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val collection = firestore.collection("listings")

    suspend fun uploadListing(listingDto: ListingDto): String {
        val docRef = collection.document()
        val loc = GeoLocation(listingDto.location.latitude, listingDto.location.longitude)
        val hash = GeoFireUtils.getGeoHashForLocation(loc)
        
        val newDto = listingDto.copy(id = docRef.id, geoHash = hash, l = listOf(loc.latitude, loc.longitude))
        docRef.set(newDto).await()
        return docRef.id
    }

    fun getNearbyListings(center: GeoPoint, radiusKm: Double): Flow<List<ListingDto>> = callbackFlow {
        val centerLoc = GeoLocation(center.lat, center.lng)
        val radiusInM = radiusKm * 1000.0
        val bounds = GeoFireUtils.getGeoHashQueryBounds(centerLoc, radiusInM)

        val listeners = mutableListOf<com.google.firebase.firestore.ListenerRegistration>()
        val listingsMap = mutableMapOf<String, ListingDto>()

        for (b in bounds) {
            val q = collection.orderBy("geoHash").startAt(b.startHash).endAt(b.endHash)

            val reg = q.addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                
                snapshot?.documentChanges?.forEach { change ->
                    val doc = change.document
                    val dto = doc.toObject(ListingDto::class.java).copy(id = doc.id)
                    
                    if (dto.isActive) {
                        val loc = GeoLocation(dto.location.latitude, dto.location.longitude)
                        if (GeoFireUtils.getDistanceBetween(loc, centerLoc) <= radiusInM) {
                            when (change.type) {
                                DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> listingsMap[doc.id] = dto
                                DocumentChange.Type.REMOVED -> listingsMap.remove(doc.id)
                            }
                        }
                    } else if (change.type == DocumentChange.Type.MODIFIED || change.type == DocumentChange.Type.REMOVED) {
                        listingsMap.remove(doc.id)
                    }
                }
                trySend(listingsMap.values.toList())
            }
            listeners.add(reg)
        }
        awaitClose { listeners.forEach { it.remove() } }
    }
}

class FirestorePagingSource(
    private val query: Query,
    private val filterActive: Boolean = false
) : PagingSource<DocumentSnapshot, ListingDto>() {
    override suspend fun load(params: LoadParams<DocumentSnapshot>): LoadResult<DocumentSnapshot, ListingDto> {
        return try {
            var pageQuery = query.limit(params.loadSize.toLong())
            params.key?.let { pageQuery = pageQuery.startAfter(it) }
            val snapshot = pageQuery.get().await()
            var data = snapshot.toObjects(ListingDto::class.java)
            if (filterActive) {
                data = data.filter { it.isActive }
            }
            val lastDoc = if (snapshot.size() > 0) snapshot.documents[snapshot.size() - 1] else null
            LoadResult.Page(data, null, lastDoc)
        } catch (e: Exception) {
            android.util.Log.e("FirestorePagingSource", "Error loading data", e)
            LoadResult.Error(e)
        }
    }
    override fun getRefreshKey(state: PagingState<DocumentSnapshot, ListingDto>) = null
}
