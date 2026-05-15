package com.kutirakone.feature.upload

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.kutirakone.data.local.room.PendingUploadDao
import com.kutirakone.data.local.room.entity.PendingUploadEntity
import com.kutirakone.data.remote.ai.GeminiApiService
import com.kutirakone.data.remote.firestore.FirestoreListingDataSource
import com.kutirakone.data.remote.firestore.dto.toDto
import com.kutirakone.data.remote.storage.FirebaseStorageDataSource
import com.kutirakone.data.remote.storage.UploadProgress
import com.kutirakone.domain.model.CraftIdea
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.model.MaterialType
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class UploadViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val geminiApiService: GeminiApiService,
    private val storageDataSource: FirebaseStorageDataSource,
    private val firestoreDataSource: FirestoreListingDataSource,
    private val pendingUploadDao: PendingUploadDao,
    private val gson: Gson,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState.asStateFlow()

    private val _craftIdeas = MutableStateFlow<List<CraftIdea>>(emptyList())
    val craftIdeas: StateFlow<List<CraftIdea>> = _craftIdeas.asStateFlow()

    fun onPhotosSelected(uris: List<Uri>) {
        val updatedPhotos = (_uiState.value.photos + uris).take(5)
        _uiState.update { it.copy(photos = updatedPhotos) }
        if (updatedPhotos.isNotEmpty() && _uiState.value.aiClassification == null) {
            classifyFabricAsync(updatedPhotos.first())
        }
    }

    private fun classifyFabricAsync(uri: Uri) {
        _uiState.update { it.copy(isAiClassifying = true) }
        viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    val stream = context.contentResolver.openInputStream(uri)
                    BitmapFactory.decodeStream(stream).also { stream?.close() }
                }
                if (bitmap != null) {
                    val classification = geminiApiService.classifyFabric(bitmap)
                    if (classification.confidence > 0.7) {
                        _uiState.update {
                            it.copy(
                                aiClassification = classification,
                                selectedMaterial = it.selectedMaterial ?: classification.materialType,
                                color = it.color.ifBlank { classification.suggestedTags.firstOrNull() ?: "" }
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                // AI classification is best-effort; silently ignore failures
            } finally {
                _uiState.update { it.copy(isAiClassifying = false) }
            }
        }
    }

    fun removePhoto(uri: Uri) {
        _uiState.update { it.copy(photos = it.photos - uri) }
    }

    fun updateField(field: String, value: Any) {
        _uiState.update { state ->
            when (field) {
                "material"      -> state.copy(selectedMaterial = value as MaterialType)
                "length"        -> state.copy(lengthMeters = value as String)
                "width"         -> state.copy(widthMeters = value as String)
                "color"         -> state.copy(color = value as String)
                "description"   -> state.copy(description = value as String)
                "price"         -> state.copy(price = value as String)
                "isSwapAllowed" -> state.copy(isSwapAllowed = value as Boolean)
                "isFreeGiveaway" -> state.copy(
                    isFreeGiveaway = value as Boolean,
                    price = if (value as Boolean) "0" else state.price
                )
                "location"      -> state.copy(selectedLocation = value as GeoPoint)
                "phoneNumber"   -> state.copy(phoneNumber = value as String)
                else -> state
            }
        }
    }

    fun dismissAiChip() = _uiState.update { it.copy(aiClassification = null) }

    fun fetchCraftIdeas() {
        if (_craftIdeas.value.isNotEmpty()) return
        val state = _uiState.value
        if (state.selectedMaterial == null) return
        viewModelScope.launch {
            runCatching {
                geminiApiService.getCraftIdeas(state.selectedMaterial.name, state.lengthMeters, state.color)
            }.onSuccess { _craftIdeas.value = it }
        }
    }

    fun validateAndUpload() {
        val state = _uiState.value
        val errors = buildMap<String, String> {
            if (state.photos.isEmpty()) put("photos", "At least 1 photo is required")
            if ((state.lengthMeters.toDoubleOrNull() ?: 0.0) <= 0.0) put("length", "Length must be greater than 0")
            if (state.selectedMaterial == null) put("material", "Material type is required")
            if (state.selectedLocation == null) put("location", "Location must be selected")
        }
        if (errors.isNotEmpty()) { _uiState.update { it.copy(validationErrors = errors) }; return }

        val currentUser = auth.currentUser
        if (currentUser == null) {
            _uiState.update { it.copy(validationErrors = mapOf("auth" to "You must be signed in to submit a listing.")) }
            return
        }

        _uiState.update { it.copy(validationErrors = emptyMap(), uploadProgress = UploadProgress.Uploading(0)) }

        val listing = FabricListing(
            id = UUID.randomUUID().toString(),
            sellerId = currentUser.uid,
            sellerName = currentUser.displayName ?: currentUser.email?.substringBefore('@') ?: "User",
            sellerAvatarUrl = currentUser.photoUrl?.toString(),
            photos = state.photos.map { it.toString() },
            materialType = state.selectedMaterial!!,
            lengthMeters = state.lengthMeters.toDoubleOrNull() ?: 0.0,
            widthMeters = state.widthMeters.toDoubleOrNull(),
            color = state.color,
            description = state.description.takeIf { it.isNotBlank() },
            price = if (state.isFreeGiveaway) 0.0 else state.price.toDoubleOrNull(),
            isSwapAllowed = state.isSwapAllowed,
            isFreeGiveaway = state.isFreeGiveaway,
            location = state.selectedLocation ?: GeoPoint(12.9716, 77.5946),
            city = "Bangalore",
            geoHash = "",
            createdAt = Instant.now(),
            isActive = true,
            distanceKm = null,
            phoneNumber = state.phoneNumber.takeIf { it.isNotBlank() }
        )

        viewModelScope.launch {
            try {
                var finalUrls: List<String>? = null
                var uploadFailed = false

                storageDataSource.uploadFabricImages(listing.id, state.photos).collect { progress ->
                    _uiState.update { it.copy(uploadProgress = progress) }
                    when (progress) {
                        is UploadProgress.Complete -> finalUrls = progress.urls
                        is UploadProgress.Failed -> {
                            Log.e("UploadViewModel", "Image upload failed", progress.error)
                            uploadFailed = true
                        }
                        else -> Unit
                    }
                }

                if (uploadFailed || finalUrls == null) {
                    // Queue for retry via WorkManager
                    val pending = PendingUploadEntity(
                        serializedListing = gson.toJson(listing.toDto()),
                        imageUrisJson = gson.toJson(state.photos.map { it.toString() })
                    )
                    pendingUploadDao.insert(pending)
                    
                    // Fallback: save to Firestore anyway with local URIs so user can see it
                    val fallbackUrls = state.photos.map { it.toString() }
                    firestoreDataSource.uploadListing(listing.copy(photos = fallbackUrls).toDto())
                    
                    _uiState.update { it.copy(isSubmitted = true, uploadProgress = UploadProgress.Failed(Exception("Storage disabled. Saved with local images."))) }
                    return@launch
                }

                firestoreDataSource.uploadListing(listing.copy(photos = finalUrls!!).toDto())
                _uiState.update { s -> s.copy(isSubmitted = true, uploadProgress = UploadProgress.Complete(finalUrls!!)) }
            } catch (e: Exception) {
                Log.e("UploadViewModel", "Submit failed", e)
                val pending = PendingUploadEntity(
                    serializedListing = gson.toJson(listing.toDto()),
                    imageUrisJson = gson.toJson(state.photos.map { it.toString() })
                )
                pendingUploadDao.insert(pending)
                _uiState.update { it.copy(isSubmitted = true, uploadProgress = UploadProgress.Failed(e)) }
            }
        }
    }
}
