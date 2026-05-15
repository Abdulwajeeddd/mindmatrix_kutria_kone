package com.kutirakone.feature.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.*
import com.google.maps.android.compose.clustering.Clustering
import com.google.maps.android.clustering.ClusterItem
import com.kutirakone.core.ui.components.FabricCard
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.MaterialType
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import kotlinx.coroutines.launch

data class ListingClusterItem(
    val listing: FabricListing
) : ClusterItem {
    override fun getPosition(): LatLng = LatLng(listing.location.lat, listing.location.lng)
    override fun getTitle(): String = listing.materialType.name
    override fun getSnippet(): String = listing.description ?: ""
    override fun getZIndex(): Float? = null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onNavigateBack: () -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()
    
    val userLoc by viewModel.userLocation.collectAsState()
    val radius by viewModel.selectedRadius.collectAsState()
    val material by viewModel.filterMaterial.collectAsState()
    val listings by viewModel.listings.collectAsState()
    val selectedListing by viewModel.selectedListing.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.fetchLocation() }

    var isMapLoaded by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            viewModel.fetchLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val defaultLocation = LatLng(20.5937, 78.9629)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userLoc ?: defaultLocation, 13f)
    }

    LaunchedEffect(userLoc) {
        userLoc?.let {
            if (!isMapLoaded) {
                cameraPositionState.position = CameraPosition.fromLatLngZoom(it, 13f)
            }
        }
    }

    val mapProperties = remember(isDark, userLoc) {
        MapProperties(
            isMyLocationEnabled = userLoc != null && ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED,
            mapStyleOptions = try {
                MapStyleOptions.loadRawResourceStyle(
                    context, 
                    if (isDark) context.resources.getIdentifier("map_style_dark", "raw", context.packageName) 
                    else context.resources.getIdentifier("map_style_light", "raw", context.packageName)
                )
            } catch (e: Exception) { null }
        )
    }

    val clusterItems = remember(listings) { listings.map { ListingClusterItem(it) } }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties,
            uiSettings = MapUiSettings(zoomControlsEnabled = false),
            onMapLoaded = { isMapLoaded = true },
            onMapClick = { viewModel.selectListing(null) }
        ) {
            userLoc?.let { loc ->
                Circle(
                    center = loc,
                    radius = radius * 1000.0,
                    fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    strokeColor = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2f
                )
            }

            Clustering(
                items = clusterItems,
                onClusterItemClick = { item ->
                    viewModel.selectListing(item.listing)
                    false
                },
                clusterItemContent = { item ->
                    val color = when (item.listing.materialType) {
                        MaterialType.SILK -> Color(0xFF9C27B0)
                        MaterialType.COTTON -> Color(0xFF4CAF50)
                        MaterialType.WOOL -> Color(0xFFFFC107)
                        else -> Color.Gray
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item.listing.materialType.name.take(1), color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            )
        }

        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = 48.dp, start = 16.dp, end = 72.dp)
                .clickable { },
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Search fabrics nearby...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        FloatingActionButton(
            onClick = { showFilterSheet = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 16.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.FilterList, contentDescription = "Filter")
        }

        AnimatedVisibility(
            visible = selectedListing != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
        ) {
            selectedListing?.let { listing ->
                FabricCard(
                    listing = listing,
                    onSwapClick = {},
                    onBuyClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Filter by Radius", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Slider(
                        value = radius.toFloat(),
                        onValueChange = { viewModel.selectedRadius.value = it.toInt() },
                        valueRange = 1f..50f,
                        steps = 48,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("${radius}km", style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Filter by Material", style = MaterialTheme.typography.titleMedium)
                
                ScrollableTabRow(
                    selectedTabIndex = MaterialType.values().indexOf(material).takeIf { it >= 0 } ?: 0,
                    modifier = Modifier.padding(vertical = 8.dp),
                    edgePadding = 0.dp,
                    indicator = {},
                    divider = {}
                ) {
                    MaterialType.values().forEach { type ->
                        FilterChip(
                            selected = material == type,
                            onClick = { viewModel.filterMaterial.value = if (material == type) null else type },
                            label = { Text(type.name) },
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                Text("âœ¨ ${listings.size} scraps found in this area", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { showFilterSheet = false }, modifier = Modifier.fillMaxWidth()) {
                    Text("Apply Filters")
                }
            }
        }
    }
}
