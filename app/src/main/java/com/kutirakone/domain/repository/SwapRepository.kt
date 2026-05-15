package com.kutirakone.domain.repository

import com.kutirakone.domain.model.SwapRequest
import kotlinx.coroutines.flow.Flow

interface SwapRepository {
    suspend fun proposeSwap(request: SwapRequest)
    suspend fun acceptSwap(requestId: String)
    suspend fun rejectSwap(requestId: String)
    suspend fun cancelSwap(requestId: String)
    fun getMySwapRequests(): Flow<List<SwapRequest>>
}
