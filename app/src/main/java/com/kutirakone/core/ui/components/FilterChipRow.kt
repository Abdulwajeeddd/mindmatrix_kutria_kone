package com.kutirakone.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kutirakone.core.ui.theme.KutiraKoneTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChipRow(
    selectedType: String,
    onTypeSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val materialTypes = listOf("All", "Silk", "Cotton", "Wool", "Linen", "Other")

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(materialTypes) { type ->
            val isSelected = selectedType == type
            
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                label = "chip_color"
            )
            
            val badgeColor = when (type.lowercase()) {
                "silk" -> Color(0xFF9C27B0)
                "cotton" -> Color(0xFF4CAF50)
                "wool" -> Color(0xFFFFC107)
                "linen" -> Color(0xFF795548)
                "other" -> Color(0xFF9E9E9E)
                else -> Color.Transparent
            }

            FilterChip(
                selected = isSelected,
                onClick = { onTypeSelected(type) },
                label = { Text(type) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = containerColor,
                    containerColor = containerColor
                ),
                leadingIcon = if (type != "All") {
                    {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                        )
                    }
                } else null
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FilterChipRowPreview() {
    KutiraKoneTheme {
        FilterChipRow(
            selectedType = "Cotton",
            onTypeSelected = {}
        )
    }
}
