package com.kutirakone.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kutirakone.core.ui.theme.KutiraKoneTheme
import com.kutirakone.domain.model.FabricListing

@Composable
fun FabricCard(
    listing: FabricListing,
    onSwapClick: () -> Unit,
    onBuyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = listing.photos.firstOrNull(),
                    contentDescription = "Fabric image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                )
                
                val badgeColor = when (listing.materialType.name.lowercase()) {
                    "silk" -> Color(0xFF9C27B0) // Purple
                    "cotton" -> Color(0xFF4CAF50) // Green
                    "wool" -> Color(0xFFFFC107) // Amber
                    else -> Color(0xFF9E9E9E) // Gray
                }
                
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Text(
                        text = listing.materialType.name,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${listing.lengthMeters} meters",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = listing.sellerName.take(1).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                val distanceText = listing.distanceKm?.let { " • ${String.format("%.1f", it)} km" } ?: ""
                val phoneText = listing.phoneNumber?.let { " • 📞 $it" } ?: ""
                Text(
                    text = "${listing.city}$distanceText$phoneText",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onSwapClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Swap")
                    }
                    Button(
                        onClick = onBuyClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Buy")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FabricCardPreview() {
    KutiraKoneTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            FabricCard(
                listing = FabricListing(
                    id = "1",
                    sellerId = "s1",
                    sellerName = "Aarti",
                    sellerAvatarUrl = null,
                    photos = listOf("https://example.com/image.jpg"),
                    materialType = com.kutirakone.domain.model.MaterialType.SILK,
                    lengthMeters = 2.5,
                    widthMeters = null,
                    color = "Red",
                    description = "Test",
                    price = null,
                    isSwapAllowed = true,
                    isFreeGiveaway = false,
                    location = com.kutirakone.domain.model.GeoPoint(19.0, 72.0),
                    city = "Mumbai",
                    geoHash = "te7",
                    createdAt = java.time.Instant.now(),
                    isActive = true,
                    distanceKm = 1.2,
                    phoneNumber = "9876543210"
                ),
                onSwapClick = {},
                onBuyClick = {}
            )
        }
    }
}
