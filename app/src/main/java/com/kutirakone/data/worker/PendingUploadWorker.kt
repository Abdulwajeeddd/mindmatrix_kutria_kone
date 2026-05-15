package com.kutirakone.data.worker
import android.content.Context
import android.net.Uri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kutirakone.data.local.room.PendingUploadDao
import com.kutirakone.data.remote.firestore.FirestoreListingDataSource
import com.kutirakone.data.remote.firestore.dto.ListingDto
import com.kutirakone.data.remote.storage.FirebaseStorageDataSource
import com.kutirakone.data.remote.storage.UploadProgress
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach

@HiltWorker
class PendingUploadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val pendingUploadDao: PendingUploadDao,
    private val firestoreDataSource: FirestoreListingDataSource,
    private val storageDataSource: FirebaseStorageDataSource,
    private val gson: Gson
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val pending = pendingUploadDao.getAll()
        if (pending.isEmpty()) return Result.success()
        var allSuccess = true
        for (upload in pending) {
            try {
                val dto = gson.fromJson(upload.serializedListing, ListingDto::class.java)
                val type = object : TypeToken<List<String>>() {}.type
                val uris = gson.fromJson<List<String>>(upload.imageUrisJson, type).map { Uri.parse(it) }
                var finalUrls: List<String>? = null
                storageDataSource.uploadFabricImages(dto.id, uris).onEach { progress ->
                    if (progress is UploadProgress.Complete) finalUrls = progress.urls
                    else if (progress is UploadProgress.Failed) throw progress.error
                }.collect()
                if (finalUrls != null) {
                    firestoreDataSource.uploadListing(dto.copy(photos = finalUrls!!))
                    pendingUploadDao.deleteById(upload.localId)
                } else allSuccess = false
            } catch (e: Exception) { allSuccess = false }
        }
        return if (allSuccess) Result.success() else Result.retry()
    }
}
