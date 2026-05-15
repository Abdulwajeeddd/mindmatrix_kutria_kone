package com.kutirakone.feature.ideas

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kutirakone.core.analytics.AnalyticsHelper
import com.kutirakone.core.ui.UiEvent
import com.kutirakone.data.remote.ai.GeminiApiService
import com.kutirakone.domain.model.CraftIdea
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IdeasViewModel @Inject constructor(
    private val aiService: GeminiApiService,
    private val analyticsHelper: AnalyticsHelper
) : ViewModel() {

    private val _ideas = MutableStateFlow<List<CraftIdea>>(emptyList())
    val ideas: StateFlow<List<CraftIdea>> = _ideas.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    fun generateIdeas(description: String) {
        if (description.isBlank()) {
            viewModelScope.launch { _uiEvent.emit(UiEvent.ShowSnackbar("Please describe your scrap.")) }
            return
        }

        _isLoading.value = true
        _ideas.value = emptyList()

        viewModelScope.launch {
            try {
                // Parsing basic text for the AI prompt
                val result = aiService.getCraftIdeas("Mixed", "Unknown", description)
                _ideas.value = result
                analyticsHelper.logIdeaGenerated("Mixed")
            } catch (e: Exception) {
                Log.e("IdeasViewModel", "Failed to fetch craft ideas", e)
                val msg = when {
                    e.message?.contains("API_KEY", ignoreCase = true) == true ||
                    e.message?.contains("API key", ignoreCase = true) == true ||
                    e.message?.contains("403") == true ||
                    e.message?.contains("401") == true -> "Invalid Gemini API key. Please check your configuration."
                    e.message?.contains("UnknownHost", ignoreCase = true) == true ||
                    e.message?.contains("network", ignoreCase = true) == true -> "Network error. Please check your connection."
                    else -> "Failed to generate ideas: ${e.message?.take(80) ?: "Unknown error"}"
                }
                _uiEvent.emit(UiEvent.ShowSnackbar(msg))
            } finally {
                _isLoading.value = false
            }
        }
    }
}
