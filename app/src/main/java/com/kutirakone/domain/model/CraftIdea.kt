package com.kutirakone.domain.model

enum class Difficulty {
    BEGINNER, INTERMEDIATE, ADVANCED
}

data class CraftIdea(
    val id: String,
    val title: String,
    val description: String,
    val requiredMaterials: List<String>,
    val difficultyLevel: Difficulty,
    val estimatedTimeMinutes: Int,
    val imagePromptDescription: String
)
