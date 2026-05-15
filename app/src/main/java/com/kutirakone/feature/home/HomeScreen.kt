package com.kutirakone.feature.home

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.kutirakone.core.ui.components.FabricCard
import com.kutirakone.domain.model.FabricListing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    snackbarHostState: SnackbarHostState,
    onNavigateToUpload: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listings = viewModel.listings.collectAsLazyPagingItems()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> if (isGranted) viewModel.fetchLocation() }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            viewModel.fetchLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    var isSearchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(uiState.filters.query) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var selectedListingForPayment by remember { mutableStateOf<FabricListing?>(null) }
    
    var showSwapDialog by remember { mutableStateOf(false) }
    var selectedListingForSwap by remember { mutableStateOf<FabricListing?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Canvas logo mark
                        Canvas(modifier = Modifier.size(28.dp)) {
                            val c = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(Color(0xFFE07B39), radius = size.minDimension / 2f)
                            drawLine(Color.White, Offset(c.x - 7f, c.y), Offset(c.x + 7f, c.y), 3f, StrokeCap.Round)
                            drawLine(Color.White, Offset(c.x, c.y - 7f), Offset(c.x, c.y + 7f), 3f, StrokeCap.Round)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kutira-Kone", style = MaterialTheme.typography.titleLarge)
                    }
                },
                actions = {
                    IconButton(onClick = { isSearchExpanded = true }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = onNavigateToNotifications) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToUpload,
                icon = { Icon(Icons.Default.Add, contentDescription = "List a Scrap") },
                text = { Text("List a Scrap") }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Column(modifier = Modifier.fillMaxSize()) {
                FilterSection(
                    filters = uiState.filters,
                    onFilterChange = { viewModel.applyFilter(it) }
                )

                val pullRefreshState = rememberPullToRefreshState()
                if (pullRefreshState.isRefreshing) {
                    LaunchedEffect(true) { listings.refresh() }
                }
                LaunchedEffect(listings.loadState.refresh) {
                    if (listings.loadState.refresh !is LoadState.Loading) {
                        pullRefreshState.endRefresh()
                    }
                }

                Box(modifier = Modifier.fillMaxSize().weight(1f).nestedScroll(pullRefreshState.nestedScrollConnection)) {
                    when {
                        listings.loadState.refresh is LoadState.Loading && listings.itemCount == 0 -> {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        }
                        listings.loadState.refresh is LoadState.Error -> {
                            val error = (listings.loadState.refresh as LoadState.Error).error
                            HomeErrorState(error.message, onRetry = { listings.retry() }, modifier = Modifier.align(Alignment.Center))
                        }
                        listings.itemCount == 0 && listings.loadState.refresh is LoadState.NotLoading -> {
                            HomeEmptyState(modifier = Modifier.align(Alignment.Center))
                        }
                        else -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                contentPadding = PaddingValues(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(listings.itemCount) { index ->
                                    val listing = listings[index]
                                    if (listing != null) {
                                        FabricCard(
                                            listing = listing,
                                            onSwapClick = { 
                                                selectedListingForSwap = listing
                                                showSwapDialog = true
                                            },
                                            onBuyClick = { 
                                                selectedListingForPayment = listing
                                                showPaymentDialog = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    PullToRefreshContainer(state = pullRefreshState, modifier = Modifier.align(Alignment.TopCenter))
                }
            }

            if (isSearchExpanded) {
                @OptIn(ExperimentalMaterial3Api::class)
                DockedSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = {
                        isSearchExpanded = false
                        viewModel.search(it)
                    },
                    active = isSearchExpanded,
                    onActiveChange = { isSearchExpanded = it },
                    placeholder = { Text("Search fabrics...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    uiState.recentSearches.forEach { search ->
                        ListItem(
                            headlineContent = { Text(search) },
                            leadingContent = { Icon(imageVector = Icons.Filled.History, contentDescription = null) },
                            modifier = Modifier.clickable {
                                searchQuery = search
                                isSearchExpanded = false
                                viewModel.search(search)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showPaymentDialog && selectedListingForPayment != null) {
        PaymentOptionDialog(
            onDismiss = { showPaymentDialog = false },
            onConfirm = { paymentMethod ->
                viewModel.requestToBuy(selectedListingForPayment!!, paymentMethod)
                showPaymentDialog = false
                selectedListingForPayment = null
            }
        )
    }
    
    if (showSwapDialog && selectedListingForSwap != null) {
        SwapOptionDialog(
            onDismiss = { showSwapDialog = false },
            onConfirm = { phoneNumber ->
                viewModel.requestToSwap(selectedListingForSwap!!, phoneNumber)
                showSwapDialog = false
                selectedListingForSwap = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSection(filters: SearchFilters, onFilterChange: (SearchFilters) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            val radii = listOf(5, 10, 25, 50)
            radii.forEachIndexed { index, radius ->
                SegmentedButton(
                    selected = filters.radiusKm == radius,
                    onClick = { onFilterChange(filters.copy(radiusKm = radius)) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = radii.size)
                ) { Text("${radius}km") }
            }
        }
    }
}

@Composable
fun HomeErrorState(message: String?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Something went wrong", style = MaterialTheme.typography.titleMedium)
            Text(message ?: "Unknown error", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onRetry) { Text("Retry") }
        }
    }
}

@Composable
fun HomeEmptyState(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    Column(modifier = modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val w = size.width; val h = size.height
            drawRect(color = primary.copy(alpha = 0.2f), topLeft = Offset(w * 0.2f, h * 0.3f),
                size = androidx.compose.ui.geometry.Size(w * 0.6f, h * 0.5f))
            drawLine(primary, Offset(w * 0.8f, h * 0.5f), Offset(w * 0.5f, h * 0.9f), 6f, StrokeCap.Round)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("No fabrics found nearby", style = MaterialTheme.typography.titleMedium)
        Text("Try expanding your search radius.", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PaymentOptionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedOption by remember { mutableStateOf("Cash on Delivery") }
    val options = listOf("Cash on Delivery", "UPI", "Credit/Debit Card")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Select Payment Option") },
        text = {
            Column {
                options.forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedOption = option }
                            .padding(vertical = 8.dp)
                    ) {
                        RadioButton(
                            selected = (selectedOption == option),
                            onClick = { selectedOption = option }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = option)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selectedOption) }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SwapOptionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Swap Request") },
        text = {
            Column {
                Text("Enter your phone number so the seller can contact you to arrange the swap.")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(phoneNumber) },
                enabled = phoneNumber.isNotBlank()
            ) { Text("Send Request") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
