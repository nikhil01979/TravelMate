package com.example.travelmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.travelmate.data.model.Place
import com.example.travelmate.viewmodel.ExploreViewModel

// Screen colors
private val SavedNavy = Color(0xFF173B68)
private val SavedOrange = Color(0xFFFF8A35)
private val SavedGray = Color(0xFF718096)
private val ScreenBg = Color(0xFFF6F8FB)

@Composable
fun SavedPlacesScreen(
    exploreViewModel: ExploreViewModel,
    onBackClick: () -> Unit,
    onPlaceSelected: () -> Unit
) {
    val state by exploreViewModel.state.collectAsStateWithLifecycle()

    // Load saved places
    LaunchedEffect(Unit) {
        exploreViewModel.loadSavedPlaces()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .padding(16.dp)
    ) {
        // Screen header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = SavedNavy
                )
            }

            Text(
                "Saved Destinations",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = SavedNavy
            )
        }

        Spacer(Modifier.height(16.dp))

        // Empty state
        if (state.savedPlaces.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = SavedGray,
                        modifier = Modifier.size(40.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "No saved destinations yet.",
                        fontWeight = FontWeight.SemiBold,
                        color = SavedNavy
                    )

                    Text(
                        "Explore and save your favourite places!",
                        color = SavedGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        } else {
            // Saved places list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = state.savedPlaces,
                    key = { it.placeId }
                ) { place ->
                    // Destination card
                    SavedPlaceCard(
                        place = place,
                        onViewMap = {
                            exploreViewModel.selectSavedPlace(place)
                            onPlaceSelected()
                        },
                        onDelete = {
                            exploreViewModel.removeSavedPlace(place.placeId)
                        }
                    )
                }
            }
        }
    }
}

// Saved place card
@Composable
private fun SavedPlaceCard(
    place: Place,
    onViewMap: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Place details
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = SavedOrange,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = place.name,
                        color = SavedNavy,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = place.address,
                        color = SavedGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Delete button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove destination",
                        tint = Color(0xFFD9534F)
                    )
                }
            }

            HorizontalDivider(color = Color(0xFFEEEEEE))

            // Map action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onViewMap,
                    contentPadding = PaddingValues(
                        horizontal = 8.dp,
                        vertical = 4.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        tint = SavedNavy,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = "View on Map",
                        color = SavedNavy
                    )
                }
            }
        }
    }
}

// Screen preview
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SavedPlacesScreenPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBg)
                .padding(16.dp)
        ) {
            // Preview header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = SavedNavy
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    "Saved Destinations",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SavedNavy
                )
            }

            Spacer(Modifier.height(16.dp))

            // Sample places
            val samplePlaces = listOf(
                "Eiffel Tower" to "7th arrondissement of Paris, France",
                "Tower Bridge" to "River Thames, London, UK",
                "Colosseum" to "Rome, Italy"
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                samplePlaces.forEach { (name, address) ->
                    // Preview card
                    PreviewSavedPlaceCard(name, address)
                }
            }
        }
    }
}

// Preview place card
@Composable
private fun PreviewSavedPlaceCard(
    name: String,
    address: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            // Place information
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = SavedOrange,
                    modifier = Modifier.size(26.dp)
                )

                Spacer(Modifier.width(10.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        name,
                        fontWeight = FontWeight.SemiBold,
                        color = SavedNavy
                    )
                    Text(
                        address,
                        color = SavedGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color(0xFFD9534F)
                )
            }

            // Card divider
            HorizontalDivider(
                modifier = Modifier.padding(top = 6.dp),
                color = Color(0xFFEEEEEE)
            )

            // Map preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {}) {
                    Icon(
                        Icons.Default.Map,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("View on Map", color = SavedNavy)
                }
            }
        }
    }
}