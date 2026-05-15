package com.kutirakone.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun EmptyStateIllustration(
    title: String,
    message: String,
    ctaText: String,
    onCtaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(150.dp)) {
            val width = size.width
            val height = size.height

            // Fabric Bolt
            drawRect(
                color = secondaryColor.copy(alpha = 0.2f),
                topLeft = Offset(width * 0.2f, height * 0.3f),
                size = Size(width * 0.6f, height * 0.5f)
            )
            drawRect(
                color = secondaryColor,
                topLeft = Offset(width * 0.2f, height * 0.3f),
                size = Size(width * 0.6f, height * 0.5f),
                style = Stroke(width = 4f)
            )

            // Thread
            val threadPath = Path().apply {
                moveTo(width * 0.8f, height * 0.5f)
                cubicTo(
                    width * 0.9f, height * 0.4f,
                    width * 0.9f, height * 0.8f,
                    width * 0.7f, height * 0.9f
                )
                cubicTo(
                    width * 0.5f, height * 1.0f,
                    width * 0.3f, height * 0.8f,
                    width * 0.4f, height * 0.7f
                )
            }
            drawPath(
                path = threadPath,
                color = primaryColor,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            
            // Needle
            drawLine(
                color = Color.Gray,
                start = Offset(width * 0.4f, height * 0.7f),
                end = Offset(width * 0.2f, height * 0.6f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onCtaClick) { Text(ctaText) }
    }
}
