package com.kutirakone.domain.usecase.ai

import com.kutirakone.domain.model.FabricClassification
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.domain.repository.AIRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ClassifyFabricUseCaseTest {
    private lateinit var repository: AIRepository
    private lateinit var useCase: ClassifyFabricUseCase

    @BeforeEach
    fun setup() {
        repository = mockk()
        useCase = ClassifyFabricUseCase(repository)
    }

    @Test
    fun "when repository succeeds, returns success result"() = runTest {
        val classification = FabricClassification(MaterialType.COTTON, 0.9, listOf("soft"))
        coEvery { repository.classifyFabricImage(any()) } returns classification

        val result = useCase(ByteArray(0))
        assertTrue(result.isSuccess)
        assertEquals(classification, result.getOrNull())
    }

    @Test
    fun "when repository fails, returns failure result"() = runTest {
        coEvery { repository.classifyFabricImage(any()) } throws Exception("AI error")

        val result = useCase(ByteArray(0))
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Failed to classify fabric") == true)
    }
}
