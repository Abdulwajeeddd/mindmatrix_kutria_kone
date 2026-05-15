package com.kutirakone.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kutirakone.data.remote.firestore.dto.SwapDto
import com.kutirakone.data.remote.firestore.dto.toDomain
import com.kutirakone.data.remote.firestore.dto.toDto
import com.kutirakone.domain.model.SwapRequest
import com.kutirakone.domain.model.SwapStatus
import com.kutirakone.domain.repository.SwapRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/*
 * Firebase Cloud Function Stub (TypeScript)
 * 
 * import * as functions from 'firebase-functions';
 * import * as admin from 'firebase-admin';
 * admin.initializeApp();
 * 
 * export const sendSwapNotification = functions.firestore
 *   .document('swaps/{swapId}')
 *   .onCreate(async (snap, context) => {
 *     const data = snap.data();
 *     const toUserSnap = await admin.firestore().collection('users').doc(data.toUserId).get();
 *     const fcmToken = toUserSnap.data()?.fcmToken;
 *     
 *     if (fcmToken) {
 *       const payload = {
 *         notification: {
 *           title: 'New Swap Request!',
 *           body: You received a swap request.
 *         },
 *         data: { type: 'SWAP_PROPOSED', swapId: context.params.swapId }
 *       };
 *       await admin.messaging().sendToDevice(fcmToken, payload);
 *     }
 *   });
 */

/*
 * Firestore Security Rules for 'swaps' collection:
 * match /swaps/{swapId} {
 *   allow read: if request.auth != null && (resource.data.fromUserId == request.auth.uid || resource.data.toUserId == request.auth.uid);
 *   allow create: if request.auth != null && request.resource.data.fromUserId == request.auth.uid;
 *   allow update: if request.auth != null && (
 *     (resource.data.toUserId == request.auth.uid && request.resource.data.status in ['ACCEPTED', 'REJECTED']) ||
 *     (resource.data.fromUserId == request.auth.uid && request.resource.data.status == 'CANCELLED')
 *   );
 * }
 */

class SwapRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : SwapRepository {
    private val collection = firestore.collection("swaps")

    override suspend fun proposeSwap(swap: SwapRequest) {
        val dto = swap.toDto()
        collection.document().set(dto).await()
    }

    override suspend fun acceptSwap(swapId: String) {
        val swapDoc = collection.document(swapId).get().await()
        val requestedListingId = swapDoc.getString("requestedListingId")
        val offeredListingId = swapDoc.getString("offeredListingId")
        
        firestore.runBatch { batch ->
            batch.update(collection.document(swapId), mapOf(
                "status" to SwapStatus.ACCEPTED.name,
                "updatedAtMillis" to System.currentTimeMillis()
            ))
            
            if (!requestedListingId.isNullOrBlank()) {
                batch.update(firestore.collection("listings").document(requestedListingId), "isActive", false)
            }
            if (!offeredListingId.isNullOrBlank()) {
                batch.update(firestore.collection("listings").document(offeredListingId), "isActive", false)
            }
        }.await()
    }

    override suspend fun rejectSwap(swapId: String) {
        updateStatus(swapId, SwapStatus.REJECTED)
    }

    override suspend fun cancelSwap(swapId: String) {
        updateStatus(swapId, SwapStatus.CANCELLED)
    }
    
    private suspend fun updateStatus(swapId: String, status: SwapStatus) {
        collection.document(swapId).update(
            "status", status.name,
            "updatedAtMillis", System.currentTimeMillis()
        ).await()
    }

    override fun getMySwapRequests(): Flow<List<SwapRequest>> = callbackFlow {
        val uid = auth.currentUser?.uid ?: return@callbackFlow
        val listener = collection
            .where(Filter.or(
                Filter.equalTo("fromUserId", uid),
                Filter.equalTo("toUserId", uid)
            ))
            .addSnapshotListener { snapshot, e ->
                if (e != null) { close(e); return@addSnapshotListener }
                val swaps = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(SwapDto::class.java)?.copy(id = doc.id)?.toDomain()
                }?.sortedByDescending { it.createdAt } ?: emptyList()
                trySend(swaps)
            }
        awaitClose { listener.remove() }
    }
}
