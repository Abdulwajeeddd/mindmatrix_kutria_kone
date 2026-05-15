package com.kutirakone.feature.upload

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.kutirakone.domain.model.GeoPoint
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.kutirakone.core.ui.components.ImagePickerSheet
import com.kutirakone.domain.model.CraftIdea
import com.kutirakone.domain.model.MaterialType
import com.kutirakone.data.remote.storage.UploadProgress

@Composable
fun StepIndicator(currentStep: Int, totalSteps: Int) {
    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        for (i in 0 until totalSteps) {
            val color = if (i <= currentStep) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
            if (i < totalSteps - 1) Spacer(modifier = Modifier.width(8.dp))
        }
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    onNavigateBack: () -> Unit,
    viewModel: UploadViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val craftIdeas by viewModel.craftIdeas.collectAsState()
    var currentStep by remember { mutableIntStateOf(0) }
    
    BackHandler {
        if (currentStep > 0) currentStep-- else onNavigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("List a Scrap") },
                navigationIcon = {
                    IconButton(onClick = { if (currentStep > 0) currentStep-- else onNavigateBack() }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            )
        },
        bottomBar = {
            if (!uiState.isSubmitted) {
                BottomAppBar {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        if (currentStep > 0) {
                            OutlinedButton(onClick = { currentStep-- }) { Text("Back") }
                        } else Spacer(modifier = Modifier.width(1.dp))

                        if (currentStep < 2) {
                            Button(onClick = { 
                                if (currentStep == 1) viewModel.fetchCraftIdeas()
                                currentStep++ 
                            }) { Text("Next") }
                        } else {
                            val isUploading = uiState.uploadProgress is UploadProgress.Uploading
                            Button(
                                onClick = { if (!isUploading) viewModel.validateAndUpload() },
                                enabled = !isUploading
                            ) {
                                if (isUploading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Uploading...")
                                } else {
                                    Text("Submit")
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            StepIndicator(currentStep, 3)

            AnimatedContent(targetState = currentStep) { step ->
                when (step) {
                    0 -> Step1Photos(uiState, viewModel)
                    1 -> Step2Details(uiState, viewModel)
                    2 -> Step3Review(uiState, craftIdeas)
                }
            }
        }
    }
    
    if (uiState.isSubmitted) {
        AlertDialog(
            onDismissRequest = onNavigateBack,
            title = { Text("Success") },
            text = { Text("Your listing has been submitted.") },
            confirmButton = { Button(onClick = onNavigateBack) { Text("OK") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step1Photos(uiState: UploadUiState, viewModel: UploadViewModel) {
    var showPicker by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .clickable { showPicker = true },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                Text("Tap to add photos (Max 5)", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (uiState.validationErrors.containsKey("photos")) {
            Text(uiState.validationErrors["photos"]!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isAiClassifying) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI is analyzing...", style = MaterialTheme.typography.labelMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        uiState.aiClassification?.let { ai ->
            SuggestionChip(
                onClick = { viewModel.dismissAiChip() },
                label = { Text("âœ¦ AI: ${ai.materialType.name} detected") },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFFE1BEE7))
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.photos) { uri ->
                Box(modifier = Modifier.size(100.dp)) {
                    AsyncImage(model = uri, contentDescription = null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                    IconButton(
                        onClick = { viewModel.removePhoto(uri) },
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).background(Color.Black.copy(0.5f), CircleShape).size(24.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    if (showPicker) {
        ImagePickerSheet(onImagesSelected = { viewModel.onPhotosSelected(it) }, onDismiss = { showPicker = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step2Details(uiState: UploadUiState, viewModel: UploadViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Material Type*", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            items(MaterialType.values()) { type ->
                FilterChip(
                    selected = uiState.selectedMaterial == type,
                    onClick = { viewModel.updateField("material", type) },
                    label = { Text(type.name) }
                )
            }
        }
        if (uiState.validationErrors.containsKey("material")) {
            Text(uiState.validationErrors["material"]!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = uiState.lengthMeters,
                onValueChange = { viewModel.updateField("length", it) },
                label = { Text("Length (m)*") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                isError = uiState.validationErrors.containsKey("length"),
                supportingText = { if (uiState.validationErrors.containsKey("length")) Text(uiState.validationErrors["length"]!!) }
            )
            OutlinedTextField(
                value = uiState.widthMeters,
                onValueChange = { viewModel.updateField("width", it) },
                label = { Text("Width (m)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = uiState.color,
            onValueChange = { viewModel.updateField("color", it) },
            label = { Text("Color") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )
        
        OutlinedTextField(
            value = uiState.phoneNumber,
            onValueChange = { viewModel.updateField("phoneNumber", it) },
            label = { Text("Phone Number (Optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )

        OutlinedTextField(
            value = uiState.description,
            onValueChange = { if (it.length <= 300) viewModel.updateField("description", it) },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            maxLines = 4,
            supportingText = { Text("${uiState.description.length}/300", modifier = Modifier.fillMaxWidth()) }
        )

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Switch(checked = uiState.isFreeGiveaway, onCheckedChange = { viewModel.updateField("isFreeGiveaway", it) })
            Spacer(modifier = Modifier.width(8.dp))
            Text("Free Giveaway")
        }
        
        if (!uiState.isFreeGiveaway) {
            OutlinedTextField(
                value = uiState.price,
                onValueChange = { viewModel.updateField("price", it) },
                label = { Text("Price (â‚¹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
            Switch(checked = uiState.isSwapAllowed, onCheckedChange = { viewModel.updateField("isSwapAllowed", it) })
            Spacer(modifier = Modifier.width(8.dp))
            Text("Allow Swapping")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Location*", style = MaterialTheme.typography.titleMedium)
        var showMap by remember { mutableStateOf(false) }
        
        OutlinedButton(
            onClick = { showMap = true },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            val loc = uiState.selectedLocation
            Text(if (loc != null) "Location Selected: ${loc.lat.toString().take(6)}, ${loc.lng.toString().take(6)}" else "Pick on Map")
        }
        if (uiState.validationErrors.containsKey("location")) {
            Text(uiState.validationErrors["location"]!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        
        if (showMap) {
            Dialog(onDismissRequest = { showMap = false }) {
                Card(modifier = Modifier.fillMaxWidth().height(400.dp)) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text("Drag map to select location", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                        Box(modifier = Modifier.fillMaxSize()) {
                            val cameraPos = rememberCameraPositionState {
                                position = CameraPosition.fromLatLngZoom(
                                    LatLng(uiState.selectedLocation?.lat ?: 12.9716, uiState.selectedLocation?.lng ?: 77.5946), 12f
                                )
                            }
                            GoogleMap(
                                modifier = Modifier.fillMaxSize(),
                                cameraPositionState = cameraPos
                            )
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Pin",
                                modifier = Modifier.align(Alignment.Center).size(36.dp).offset(y = (-18).dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = { 
                                    val target = cameraPos.position.target
                                    viewModel.updateField("location", GeoPoint(target.latitude, target.longitude))
                                    showMap = false
                                },
                                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
                            ) {
                                Text("Confirm Location")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Step3Review(uiState: UploadUiState, craftIdeas: List<CraftIdea>) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Summary", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Material: ${uiState.selectedMaterial?.name}")
                Text("Dimensions: ${uiState.lengthMeters}m x ${uiState.widthMeters}m")
                Text("Color: ${uiState.color}")
                Text("Price: â‚¹${if(uiState.isFreeGiveaway) "0" else uiState.price}")
                Text("Swappable: ${if (uiState.isSwapAllowed) "Yes" else "No"}")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("âœ¨ AI Craft Ideas", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        
        if (craftIdeas.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text("Fetching creative ideas for this fabric...", modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(craftIdeas) { idea ->
                    Card(modifier = Modifier.width(200.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(idea.title, style = MaterialTheme.typography.labelLarge)
                            Text(idea.difficultyLevel.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(idea.description, style = MaterialTheme.typography.bodySmall, maxLines = 3)
                        }
                    }
                }
            }
        }

        // Show auth / validation errors surfaced by submit
        if (uiState.validationErrors.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            uiState.validationErrors.values.forEach { msg ->
                Text(
                    text = "⚠ $msg",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        if (uiState.uploadProgress != null) {
            Spacer(modifier = Modifier.height(24.dp))
            when (val p = uiState.uploadProgress) {
                is UploadProgress.Uploading -> {
                    LinearProgressIndicator(progress = p.percent / 100f, modifier = Modifier.fillMaxWidth())
                    Text("Uploading images: ${p.percent}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
                }
                is UploadProgress.Complete -> Text("Upload Complete! ✓", color = Color(0xFF388E3C))
                is UploadProgress.Failed -> Text("Connection unstable. Upload queued in background.", color = MaterialTheme.colorScheme.error)
                else -> Unit
            }
        }
    }
}
