package com.kutirakone.feature.swap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.SwapRequest
import com.kutirakone.domain.repository.ListingRepository
import com.kutirakone.domain.repository.SwapRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SwapViewModel @Inject constructor(
    private val swapRepository: SwapRepository,
    private val listingRepository: ListingRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    val currentUserId = auth.currentUser?.uid ?: "currentUser"

    val mySwaps = swapRepository.getMySwapRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sentRequests = mySwaps.combine(MutableStateFlow(currentUserId)) { swaps, uid ->
        swaps.filter { it.fromUserId == uid }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val receivedRequests = mySwaps.combine(MutableStateFlow(currentUserId)) { swaps, uid ->
        swaps.filter { it.toUserId == uid }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // In a real app we'd fetch these from local Room cache or Firestore
    private val _cachedListings = MutableStateFlow<Map<String, FabricListing>>(emptyMap())
    val cachedListings: StateFlow<Map<String, FabricListing>> = _cachedListings

    fun fetchListing(id: String) {
        if (id.isBlank() || _cachedListings.value.containsKey(id)) return
        viewModelScope.launch {
            val listing = listingRepository.getListingById(id)
            if (listing != null) {
                _cachedListings.value = _cachedListings.value + (id to listing)
            }
        }
    }

    fun acceptSwap(id: String) = viewModelScope.launch { swapRepository.acceptSwap(id) }
    fun rejectSwap(id: String) = viewModelScope.launch { swapRepository.rejectSwap(id) }
    fun cancelSwap(id: String) = viewModelScope.launch { swapRepository.cancelSwap(id) }
}
