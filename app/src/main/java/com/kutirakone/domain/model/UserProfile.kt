package com.kutirakone.domain.model

data class UserProfile(
    val uid: String,
    val displayName: String,
    val phoneNumber: String?,
    val photoUrl: String?,
    val city: String,
    val totalListings: Int,
    val totalSwapsCompleted: Int,
    val rating: Double?,
    val isVerified: Boolean
)
