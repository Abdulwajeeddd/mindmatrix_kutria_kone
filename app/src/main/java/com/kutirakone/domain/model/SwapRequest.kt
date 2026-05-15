package com.kutirakone.domain.model
import java.time.Instant

enum class SwapStatus {
    PENDING, ACCEPTED, REJECTED, CANCELLED
}

data class SwapRequest(
    val id: String,
    val fromUserId: String,
    val toUserId: String,
    val offeredListingId: String,
    val requestedListingId: String,
    val status: SwapStatus,
    val message: String?,
    val createdAt: Instant
)
