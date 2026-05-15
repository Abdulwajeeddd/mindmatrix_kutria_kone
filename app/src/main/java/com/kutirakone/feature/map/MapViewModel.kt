package com.kutirakone.feature.map

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.GeoPoint
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.domain.usecase.listing.GetNearbyListingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class MapViewModel @Inject constructor(
    private val getNearbyListingsUseCase: GetNearbyListingsUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    val userLocation = MutableStateFlow<LatLng?>(null)
    val selectedRadius = MutableStateFlow(5)
    val filterMaterial = MutableStateFlow<MaterialType?>(null)
    
    val selectedListing = MutableStateFlow<FabricListing?>(null)
    
    private val debouncedRadius = selectedRadius.debounce(300L)
    private val debouncedMaterial = filterMaterial.debounce(300L)

    val listings: StateFlow<List<FabricListing>> = combine(
        userLocation.filterNotNull(),
        debouncedRadius,
        debouncedMaterial
    ) { loc, radius, material ->
        Triple(loc, radius, material)
    }.flatMapLatest { (loc, radius, material) ->
        getNearbyListingsUseCase(GeoPoint(loc.latitude, loc.longitude), radius.toDouble())
            .map { list ->
                if (material != null) list.filter { it.materialType == material } else list
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @SuppressLint("MissingPermission")
    fun fetchLocation() {
        viewModelScope.launch {
            try {
                val loc = fusedLocationClient.lastLocation.await()
                if (loc != null) {
                    userLocation.value = LatLng(loc.latitude, loc.longitude)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun selectListing(listing: FabricListing?) {
        selectedListing.value = listing
    }
}
