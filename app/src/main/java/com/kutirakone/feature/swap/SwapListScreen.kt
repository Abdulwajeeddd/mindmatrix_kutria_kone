package com.kutirakone.feature.swap

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.kutirakone.domain.model.FabricListing
import com.kutirakone.domain.model.SwapRequest
import com.kutirakone.domain.model.SwapStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SwapListScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: SwapViewModel = hiltViewModel()
) {
    val sentRequests by viewModel.sentRequests.collectAsState()
    val receivedRequests by viewModel.receivedRequests.collectAsState()
    val cachedListings by viewModel.cachedListings.collectAsState()

    val tabs = listOf("Received Requests", "Sent Requests")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Swaps") })
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = pagerState.currentPage) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(title) }
                    )
                }
            }

            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val list = if (page == 0) receivedRequests else sentRequests
                val isReceived = page == 0
                
                if (list.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No requests found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(list, key = { it.id }) { swap ->
                            LaunchedEffect(swap) {
                                viewModel.fetchListing(swap.offeredListingId)
                                viewModel.fetchListing(swap.requestedListingId)
                            }
                            
                            val offered = cachedListings[swap.offeredListingId]
                            val requested = cachedListings[swap.requestedListingId]

                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = {
                                    if (it == SwipeToDismissBoxValue.EndToStart) {
                                        // Swipe only valid for rejected/cancelled
                                        true
                                    } else false
                                }
                            )

                            if (swap.status == SwapStatus.REJECTED || swap.status == SwapStatus.CANCELLED) {
                                SwipeToDismissBox(
                                    state = dismissState,
                                    backgroundContent = {
                                        Box(modifier = Modifier.fillMaxSize().background(Color.Red).padding(end = 16.dp), contentAlignment = Alignment.CenterEnd) {
                                            Text("Dismiss", color = Color.White)
                                        }
                                    }
                                ) {
                                    SwapCard(swap, offered, requested, isReceived, viewModel, onNavigateToDetail)
                                }
                            } else {
                                SwapCard(swap, offered, requested, isReceived, viewModel, onNavigateToDetail)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwapCard(
    swap: SwapRequest,
    offered: FabricListing?,
    requested: FabricListing?,
    isReceived: Boolean,
    viewModel: SwapViewModel,
    onClick: (String) -> Unit
) {
    Card(onClick = { onClick(swap.id) }, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isReceived) "Swap Request" else "Sent Request", style = MaterialTheme.typography.titleMedium)
                val badgeColor = when(swap.status) {
                    SwapStatus.PENDING -> Color(0xFFFFA000)
                    SwapStatus.ACCEPTED -> Color(0xFF388E3C)
                    else -> MaterialTheme.colorScheme.error
                }
                Badge(containerColor = badgeColor) { Text(swap.status.name, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                // Offered
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (isReceived) "They offer" else "You offer", style = MaterialTheme.typography.labelSmall)
                    AsyncImage(
                        model = offered?.photos?.firstOrNull() ?: "",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)).background(Color.LightGray)
                    )
                }
                
                Text("â†”", style = MaterialTheme.typography.headlineMedium)
                
                // Requested
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (isReceived) "You give" else "They give", style = MaterialTheme.typography.labelSmall)
                    AsyncImage(
                        model = requested?.photos?.firstOrNull() ?: "",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)).background(Color.LightGray)
                    )
                }
            }

            if (!swap.message.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = swap.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (swap.status == SwapStatus.PENDING) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    if (isReceived) {
                        OutlinedButton(onClick = { viewModel.rejectSwap(swap.id) }) { Text("Reject") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { viewModel.acceptSwap(swap.id) }) { Text("Accept") }
                    } else {
                        TextButton(onClick = { viewModel.cancelSwap(swap.id) }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                            Text("Cancel Request")
                        }
                    }
                }
            }
        }
    }
}
