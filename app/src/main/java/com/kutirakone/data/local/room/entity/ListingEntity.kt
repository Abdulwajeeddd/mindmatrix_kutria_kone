package com.kutirakone.data.local.room.entity
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.model.MaterialType
import java.time.Instant

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey val id: String, val sellerId: String, val sellerName: String, val sellerAvatarUrl: String?,
    val photos: List<String>, val materialType: MaterialType, val lengthMeters: Double, val widthMeters: Double?,
    val color: String, val description: String?, val price: Double?, val isSwapAllowed: Boolean,
    val isFreeGiveaway: Boolean, val lat: Double, val lng: Double, val city: String, val geoHash: String,
    val createdAt: Instant, val isActive: Boolean
)

fun ListingEntity.toDomain() = FabricListing(
    id, sellerId, sellerName, sellerAvatarUrl, photos, materialType, lengthMeters, widthMeters, color,
    description, price, isSwapAllowed, isFreeGiveaway, GeoPoint(lat, lng), city, geoHash, createdAt, isActive, null
)

fun FabricListing.toEntity() = ListingEntity(
    id, sellerId, sellerName, sellerAvatarUrl, photos, materialType, lengthMeters, widthMeters, color,
    description, price, isSwapAllowed, isFreeGiveaway, location.lat, location.lng, city, geoHash, createdAt, isActive
)
