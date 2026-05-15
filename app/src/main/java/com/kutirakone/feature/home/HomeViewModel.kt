package com.kutirakone.feature.home

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.usecase.listing.SearchListingsUseCase
import com.kutirakone.domain.usecase.listing.SearchParams
import com.kutirakone.domain.usecase.listing.SortOption as DomainSortOption
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

val Context.dataStore by preferencesDataStore(name = "recent_searches")

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val searchListingsUseCase: SearchListingsUseCase,
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val RECENT_SEARCHES_KEY = stringPreferencesKey("recent_searches")

    init {
        loadRecentSearches()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val listings: Flow<PagingData<FabricListing>> = _uiState
        .map { it.filters to it.userLocation }
        .distinctUntilChanged()
        .flatMapLatest { (filters, location) ->
            val domainSort = when(filters.sortBy) {
                SortOption.NEAREST -> DomainSortOption.DISTANCE
                SortOption.NEWEST -> DomainSortOption.NEWEST
                SortOption.PRICE_LOW -> DomainSortOption.PRICE_LOW_TO_HIGH
            }
            
            val geoPoint = location?.let { GeoPoint(it.latitude, it.longitude) }
            
            searchListingsUseCase(
                SearchParams(
                    query = filters.query.takeIf { it.isNotBlank() },
                    materialTypes = filters.materialTypes,
                    maxRadiusKm = filters.radiusKm,
                    sortBy = domainSort,
                    userGeoPoint = geoPoint
                )
            ).cachedIn(viewModelScope)
        }

    @SuppressLint("MissingPermission")
    fun fetchLocation() {
        viewModelScope.launch {
            try {
                val location = fusedLocationClient.lastLocation.await()
                if (location != null) {
                    _uiState.update { it.copy(userLocation = LatLng(location.latitude, location.longitude)) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun applyFilter(filters: SearchFilters) {
        _uiState.update { it.copy(filters = filters) }
        if (filters.query.isNotBlank()) {
            saveRecentSearch(filters.query)
        }
    }

    fun search(query: String) {
        val currentFilters = _uiState.value.filters
        applyFilter(currentFilters.copy(query = query))
    }

    private fun loadRecentSearches() {
        viewModelScope.launch {
            context.dataStore.data.collect { prefs ->
                val searches = prefs[RECENT_SEARCHES_KEY]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
                _uiState.update { it.copy(recentSearches = searches) }
            }
        }
    }

    private fun saveRecentSearch(query: String) {
        viewModelScope.launch {
            context.dataStore.edit { prefs ->
                val current = prefs[RECENT_SEARCHES_KEY]?.split(",")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
                current.remove(query)
                current.add(0, query)
                val newSearches = current.take(5)
                prefs[RECENT_SEARCHES_KEY] = newSearches.joinToString(",")
            }
        }
    }

    fun requestToBuy(listing: FabricListing, paymentMethod: String) {
        val currentUser = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                val notification = hashMapOf(
                    "toUserId" to listing.sellerId,
                    "fromUserId" to currentUser.uid,
                    "fromUserName" to (currentUser.displayName ?: currentUser.email?.substringBefore('@') ?: "Someone"),
                    "listingId" to listing.id,
                    "type" to "BUY_REQUEST",
                    "paymentMethod" to paymentMethod,
                    "message" to "wants to buy your ${listing.materialType.name} fabric using $paymentMethod",
                    "createdAtMillis" to System.currentTimeMillis(),
                    "read" to false
                )
                firestore.collection("notifications").add(notification).await()
                // Update UI state to show a success message (could be handled in a toast)
                _uiState.update { it.copy(error = "Buy request sent successfully!") }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun requestToSwap(listing: FabricListing, phoneNumber: String) {
        val currentUser = auth.currentUser ?: return
        viewModelScope.launch {
            try {
                val notification = hashMapOf(
                    "toUserId" to listing.sellerId,
                    "fromUserId" to currentUser.uid,
                    "fromUserName" to (currentUser.displayName ?: currentUser.email?.substringBefore('@') ?: "Someone"),
                    "listingId" to listing.id,
                    "type" to "SWAP_REQUEST",
                    "phoneNumber" to phoneNumber,
                    "message" to "wants to swap with your ${listing.materialType.name} fabric. Contact: $phoneNumber",
                    "createdAtMillis" to System.currentTimeMillis(),
                    "read" to false
                )
                firestore.collection("notifications").add(notification).await()
                
                val swapDoc = hashMapOf(
                    "fromUserId" to currentUser.uid,
                    "toUserId" to listing.sellerId,
                    "offeredListingId" to "",
                    "requestedListingId" to listing.id,
                    "status" to "PENDING",
                    "message" to "Swap request. Contact: $phoneNumber",
                    "createdAtMillis" to System.currentTimeMillis(),
                    "updatedAtMillis" to System.currentTimeMillis()
                )
                firestore.collection("swaps").add(swapDoc).await()
                
                _uiState.update { it.copy(error = "Swap request sent successfully!") }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
