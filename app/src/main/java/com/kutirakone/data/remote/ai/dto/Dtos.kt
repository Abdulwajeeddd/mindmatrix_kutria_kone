package com.kutirakone.data.remote.ai.dto

import kotlinx.serialization.Serializable

@Serializable
data class FabricClassificationDto(
    val materialType: String = "OTHER",
    val color: String = "",
    val pattern: String = "",
    val condition: String = "FAIR",
    val estimatedValue: Double = 0.0,
    val confidence: Double = 0.0
)

@Serializable
data class CraftIdeaDto(
    val title: String,
    val description: String,
    val requiredMaterials: List<String> = emptyList(),
    val difficultyLevel: String = "INTERMEDIATE",
    val estimatedTimeMinutes: Int = 0,
    val imagePromptDescription: String = ""
)
