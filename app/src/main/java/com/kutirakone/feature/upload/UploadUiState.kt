package com.kutirakone.feature.upload

import android.net.Uri
import com.kutirakone.domain.model.FabricClassification
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.data.remote.storage.UploadProgress
import com.kutirakone.domain.model.GeoPoint

data class UploadUiState(
    val photos: List<Uri> = emptyList(),
    val selectedMaterial: MaterialType? = null,
    val lengthMeters: String = "",
    val widthMeters: String = "",
    val color: String = "",
    val description: String = "",
    val price: String = "",
    val isSwapAllowed: Boolean = true,
    val isFreeGiveaway: Boolean = false,
    val aiClassification: FabricClassification? = null,
    val isAiClassifying: Boolean = false,
    val validationErrors: Map<String, String> = emptyMap(),
    val uploadProgress: UploadProgress? = null,
    val isSubmitted: Boolean = false,
    val selectedLocation: GeoPoint? = null,
    val phoneNumber: String = ""
)
