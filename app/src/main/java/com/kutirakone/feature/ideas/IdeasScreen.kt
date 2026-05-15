package com.kutirakone.feature.ideas

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kutirakone.core.ui.UiEvent
import com.kutirakone.core.ui.components.shimmer
import com.kutirakone.domain.model.CraftIdea
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeasScreen(
    snackbarHostState: SnackbarHostState,
    viewModel: IdeasViewModel = hiltViewModel()
) {
    var scrapDescription by remember { mutableStateOf("") }
    val ideas by viewModel.ideas.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collectLatest { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> snackbarHostState.showSnackbar(event.message)
                else -> {}
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("What can you make?") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            // Header — Canvas fabric-thread illustration (no resource needed)
            Canvas(modifier = Modifier.size(80.dp).align(Alignment.CenterHorizontally)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(Color(0xFFE07B39).copy(alpha = 0.15f), radius = size.minDimension / 2f)
                drawCircle(Color(0xFFE07B39), radius = size.minDimension / 2f, style = androidx.compose.ui.graphics.drawscope.Stroke(4f))
                // Thread lines
                drawLine(Color(0xFF1B6CA8), Offset(c.x - 20f, c.y), Offset(c.x + 20f, c.y), 5f, StrokeCap.Round)
                drawLine(Color(0xFF1B6CA8), Offset(c.x, c.y - 20f), Offset(c.x, c.y + 20f), 5f, StrokeCap.Round)
                drawLine(Color(0xFFC2185B), Offset(c.x - 14f, c.y - 14f), Offset(c.x + 14f, c.y + 14f), 3f, StrokeCap.Round)
                drawLine(Color(0xFFC2185B), Offset(c.x + 14f, c.y - 14f), Offset(c.x - 14f, c.y + 14f), 3f, StrokeCap.Round)
            }
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = scrapDescription,
                onValueChange = { scrapDescription = it },
                placeholder = { Text("e.g. 50cm blue silk scrap") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.generateIdeas(scrapDescription) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("✨  Generate Ideas")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    repeat(3) {
                        Box(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)).shimmer())
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(ideas) { idea -> IdeaCard(idea) }
                }
            }
        }
    }
}

@Composable
fun IdeaCard(idea: CraftIdea) {
    val context = LocalContext.current
    var isSaved by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    idea.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f)
                )
                val badgeColor = when (idea.difficultyLevel.name) {
                    "BEGINNER"     -> Color(0xFF4CAF50)
                    "INTERMEDIATE" -> Color(0xFFFFA000)
                    else           -> Color(0xFFE64A19)
                }
                Badge(containerColor = badgeColor) {
                    Text(idea.difficultyLevel.name, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "⏱ ~${idea.estimatedTimeMinutes} min",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(idea.description, style = MaterialTheme.typography.bodyMedium)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = { isSaved = !isSaved }) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = "Save Idea",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "Check out this craft idea from Kutira-Kone!\n\n${idea.title}\n\n${idea.description}")
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Idea"))
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
