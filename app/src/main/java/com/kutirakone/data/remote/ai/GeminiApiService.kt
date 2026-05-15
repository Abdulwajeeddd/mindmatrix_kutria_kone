package com.kutirakone.data.remote.ai

import android.graphics.Bitmap
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.kutirakone.data.remote.ai.dto.CraftIdeaDto
import com.kutirakone.data.remote.ai.dto.FabricClassificationDto
import com.kutirakone.domain.model.CraftIdea
import com.kutirakone.domain.model.Difficulty
import com.kutirakone.domain.model.FabricClassification
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.BuildConfig
import kotlinx.serialization.json.Json
import javax.inject.Inject

class GeminiApiService @Inject constructor() {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.0-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /**
     * Strips markdown code fences (```json ... ``` or ``` ... ```) from a Gemini response.
     * Also handles single-backtick wrapping.
     */
    private fun String.extractJson(): String {
        val trimmed = this.trim()
        // Triple backtick fence: ```json\n...\n``` or ```\n...\n```
        val tripleBacktick = Regex("^```(?:json)?\\s*\\n([\\s\\S]*?)\\n?```\\s*$")
        tripleBacktick.find(trimmed)?.groupValues?.get(1)?.let { return it.trim() }
        // Single backtick
        if (trimmed.startsWith("`") && trimmed.endsWith("`")) {
            return trimmed.drop(1).dropLast(1).trim()
        }
        return trimmed
    }

    suspend fun classifyFabric(imageBitmap: Bitmap): FabricClassification {
        val prompt = """
            You are a fabric expert. Analyze this fabric image and respond with ONLY valid JSON:
            {"materialType": "SILK|COTTON|WOOL|LINEN|OTHER", "color": "string",
            "pattern": "string", "condition": "EXCELLENT|GOOD|FAIR",
            "estimatedValue": number, "confidence": number between 0 and 1}
        """.trimIndent()

        return try {
            val response = generativeModel.generateContent(
                content {
                    image(imageBitmap)
                    text(prompt)
                }
            )
            val jsonText = response.text?.extractJson() ?: ""
            val dto = json.decodeFromString<FabricClassificationDto>(jsonText)
            FabricClassification(
                materialType = try { MaterialType.valueOf(dto.materialType) } catch (e: Exception) { MaterialType.OTHER },
                confidence = dto.confidence,
                suggestedTags = listOf(dto.color, dto.pattern, dto.condition).filter { it.isNotBlank() }
            )
        } catch (e: Exception) {
            FabricClassification(MaterialType.OTHER, 0.0, emptyList())
        }
    }

    suspend fun getCraftIdeas(materialType: String, lengthMeters: String, color: String): List<CraftIdea> {
        val prompt = """
            You are a craft expert. Based on the following fabric details:
            Material: $materialType, Color: $color, Length: $lengthMeters meters.
            Provide 3 craft ideas that can be made using this fabric.
            Respond with ONLY valid JSON array containing objects:
            [{"title": "string", "description": "string", "requiredMaterials": ["string"], "difficultyLevel": "BEGINNER|INTERMEDIATE|ADVANCED", "estimatedTimeMinutes": number, "imagePromptDescription": "string"}]
        """.trimIndent()

        val response = generativeModel.generateContent(prompt)
        val rawText = response.text
            ?: throw IllegalStateException("Gemini returned an empty response.")
        val jsonText = rawText.extractJson()
        if (jsonText.isEmpty() || jsonText == "[]") return emptyList()
        val dtos = json.decodeFromString<List<CraftIdeaDto>>(jsonText)
        return dtos.map { dto ->
            CraftIdea(
                id = java.util.UUID.randomUUID().toString(),
                title = dto.title,
                description = dto.description,
                requiredMaterials = dto.requiredMaterials,
                difficultyLevel = try { Difficulty.valueOf(dto.difficultyLevel) } catch (e: Exception) { Difficulty.INTERMEDIATE },
                estimatedTimeMinutes = dto.estimatedTimeMinutes,
                imagePromptDescription = dto.imagePromptDescription
            )
        }
    }
}
