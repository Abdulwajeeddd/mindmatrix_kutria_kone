package com.kutirakone.data.remote.firestore.dto

import com.google.firebase.firestore.DocumentId
import com.kutirakone.domain.model.SwapRequest
import com.kutirakone.domain.model.SwapStatus
import java.time.Instant

data class SwapDto(
    @DocumentId val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val offeredListingId: String = "",
    val requestedListingId: String = "",
    val status: String = "PENDING",
    val message: String? = null,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

fun SwapDto.toDomain() = SwapRequest(
    id = id,
    fromUserId = fromUserId,
    toUserId = toUserId,
    offeredListingId = offeredListingId,
    requestedListingId = requestedListingId,
    status = SwapStatus.valueOf(status),
    message = message,
    createdAt = Instant.ofEpochMilli(createdAtMillis)
)

fun SwapRequest.toDto() = SwapDto(
    id = id,
    fromUserId = fromUserId,
    toUserId = toUserId,
    offeredListingId = offeredListingId,
    requestedListingId = requestedListingId,
    status = status.name,
    message = message,
    createdAtMillis = createdAt.toEpochMilli(),
    updatedAtMillis = Instant.now().toEpochMilli()
)
