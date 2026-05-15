package com.kutirakone.data.remote.storage
import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.kutirakone.data.util.ImageCompressor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseStorageDataSource @Inject constructor(
    private val storage: FirebaseStorage,
    private val imageCompressor: ImageCompressor
) {
    fun uploadFabricImages(listingId: String, imageUris: List<Uri>): Flow<UploadProgress> = flow {
        try {
            val total = imageUris.size
            val urls = mutableListOf<String>()
            emit(UploadProgress.Uploading(0))
            for ((index, uri) in imageUris.withIndex()) {
                val bytes = imageCompressor.compressImage(uri, 1200, 85)
                val ref = storage.reference.child("listings/${listingId}/photo_${index}.jpg")
                ref.putBytes(bytes).await()
                urls.add(ref.downloadUrl.await().toString())
                emit(UploadProgress.Uploading(((index + 1f) / total * 100).toInt()))
            }
            emit(UploadProgress.Complete(urls))
        } catch (e: Exception) {
            emit(UploadProgress.Failed(e))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun deleteListingImages(listingId: String) {
        try {
            val ref = storage.reference.child("listings/${listingId}")
            ref.listAll().await().items.forEach { it.delete().await() }
        } catch (e: Exception) {}
    }
}
