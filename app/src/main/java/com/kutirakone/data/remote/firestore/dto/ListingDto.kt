package com.kutirakone.data.remote.firestore.dto

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.MaterialType
import java.time.Instant

data class ListingDto(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerAvatarUrl: String? = null,
    val photos: List<String> = emptyList(),
    val materialType: String = "",
    val lengthMeters: Double = 0.0,
    val widthMeters: Double? = null,
    val color: String = "",
    val description: String? = null,
    val price: Double? = null,
    val isSwapAllowed: Boolean = false,
    val isFreeGiveaway: Boolean = false,
    val location: GeoPoint = GeoPoint(0.0, 0.0),
    val city: String = "",
    val geoHash: String = "",
    val l: List<Double> = emptyList(),
    val createdAtMillis: Long = 0L,
    val isActive: Boolean = true,
    val phoneNumber: String? = null
)

fun ListingDto.toDomain(): FabricListing = FabricListing(
    id = id, sellerId = sellerId, sellerName = sellerName, sellerAvatarUrl = sellerAvatarUrl,
    photos = photos,
    materialType = try { MaterialType.valueOf(materialType) } catch (e: Exception) { MaterialType.OTHER },
    lengthMeters = lengthMeters,
    widthMeters = widthMeters, color = color, description = description, price = price,
    isSwapAllowed = isSwapAllowed, isFreeGiveaway = isFreeGiveaway,
    location = com.kutirakone.domain.model.GeoPoint(location.latitude, location.longitude),
    city = city, geoHash = geoHash, createdAt = Instant.ofEpochMilli(createdAtMillis),
    isActive = isActive, distanceKm = null, phoneNumber = phoneNumber
)

fun FabricListing.toDto(): ListingDto = ListingDto(
    id = id, sellerId = sellerId, sellerName = sellerName, sellerAvatarUrl = sellerAvatarUrl,
    photos = photos, materialType = materialType.name, lengthMeters = lengthMeters,
    widthMeters = widthMeters, color = color, description = description, price = price,
    isSwapAllowed = isSwapAllowed, isFreeGiveaway = isFreeGiveaway,
    location = GeoPoint(location.lat, location.lng), city = city, geoHash = geoHash,
    l = listOf(location.lat, location.lng), createdAtMillis = createdAt.toEpochMilli(),
    isActive = isActive, phoneNumber = phoneNumber
)
