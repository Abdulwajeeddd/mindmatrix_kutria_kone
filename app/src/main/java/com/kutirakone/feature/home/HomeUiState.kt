package com.kutirakone.feature.home

import com.google.android.gms.maps.model.LatLng
import com.kutirakone.domain.model.MaterialType

enum class SortOption {
    NEAREST, NEWEST, PRICE_LOW
}

data class SearchFilters(
    val query: String = "",
    val materialTypes: Set<MaterialType> = emptySet(),
    val radiusKm: Int = 10,
    val sortBy: SortOption = SortOption.NEAREST
)

data class HomeUiState(
    val filters: SearchFilters = SearchFilters(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val userLocation: LatLng? = null,
    val recentSearches: List<String> = emptyList()
)
