package com.kutirakone.domain.usecase.ai

import com.kutirakone.domain.model.FabricClassification
import com.kutirakone.domain.repository.AIRepository
import javax.inject.Inject

class ClassifyFabricUseCase @Inject constructor(
    private val repository: AIRepository
) {
    suspend operator fun invoke(imageBytes: ByteArray): Result<FabricClassification> {
        return try {
            val result = repository.classifyFabricImage(imageBytes)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to classify fabric", e))
        }
    }
}
