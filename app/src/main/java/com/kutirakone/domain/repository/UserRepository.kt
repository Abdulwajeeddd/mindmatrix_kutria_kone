package com.kutirakone.domain.repository

import com.kutirakone.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getCurrentUser(): Flow<UserProfile?>
    suspend fun updateProfile(profile: UserProfile)
    suspend fun getPublicProfile(userId: String): UserProfile?
}
