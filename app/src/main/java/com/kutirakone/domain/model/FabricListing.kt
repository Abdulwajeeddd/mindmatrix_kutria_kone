package com.kutirakone.domain.model
import java.time.Instant

enum class MaterialType {
    SILK, COTTON, WOOL, LINEN, OTHER
}

data class GeoPoint(val lat: Double, val lng: Double)

data class FabricClassification(
    val materialType: MaterialType,
    val confidence: Double,
    val suggestedTags: List<String>
)

data class FabricListing(
    val id: String,
    val sellerId: String,
    val sellerName: String,
    val sellerAvatarUrl: String?,
    val photos: List<String>,
    val materialType: MaterialType,
    val lengthMeters: Double,
    val widthMeters: Double?,
    val color: String,
    val description: String?,
    val price: Double?,
    val isSwapAllowed: Boolean,
    val isFreeGiveaway: Boolean,
    val location: GeoPoint,
    val city: String,
    val geoHash: String,
    val createdAt: Instant,
    val isActive: Boolean,
    val distanceKm: Double? = null,
    val phoneNumber: String? = null
)
