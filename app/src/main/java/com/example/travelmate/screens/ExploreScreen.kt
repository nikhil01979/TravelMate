package com.example.travelmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.sp
import com.example.travelmate.viewmodel.ExploreViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

// Screen colors
private val ExploreNavy = Color(0xFF062B68)
private val ExploreOrange = Color(0xFFFF7900)
private val ExploreGray = Color(0xFF718096)
private val ExploreBg = Color(0xFFF8FAFD)

@Composable
fun ExploreScreen(
    exploreViewModel: ExploreViewModel,
    onBackClick: () -> Unit,
    onSavedPlacesClick: () -> Unit
) {
    val state by exploreViewModel.state.collectAsState()

    // Default location
    val defaultLocation = LatLng(20.5937, 78.9629)

    // Selected coordinates
    val selectedLocation = state.selectedPlace?.let {
        LatLng(it.latitude, it.longitude)
    }

    // Map camera
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 4f)
    }

    // Update camera
    LaunchedEffect(selectedLocation) {
        selectedLocation?.let {
            cameraPositionState.position =
                CameraPosition.fromLatLngZoom(it, 15f)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ExploreBg)
    ) {
        // Screen header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ExploreNavy
                )
            }

            Column(Modifier.weight(1f)) {
                Text(
                    "Explore Destinations",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ExploreNavy
                )
                Text(
                    "Discover places for your next trip",
                    fontSize = 12.sp,
                    color = ExploreGray
                )
            }

            IconButton(onClick = onSavedPlacesClick) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = "Saved destinations",
                    tint = ExploreOrange
                )
            }
        }

        // Search field
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { exploreViewModel.updateSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            placeholder = {
                Text("Search destinations...", fontSize = 14.sp)
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = ExploreNavy
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ExploreNavy,
                unfocusedBorderColor = Color(0xFFDCE3ED),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = ExploreOrange
            )
        )

        // Loading indicator
        if (state.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = ExploreOrange
            )
        }

        // Search suggestions
        if (state.suggestions.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
                    .padding(horizontal = 16.dp)
                    .background(Color.White, RoundedCornerShape(12.dp))
            ) {
                items(state.suggestions) { suggestion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                exploreViewModel.selectPlace(suggestion.placeId)
                            }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = ExploreOrange,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            suggestion.description,
                            fontSize = 13.sp,
                            color = ExploreNavy
                        )
                    }

                    HorizontalDivider(color = Color(0xFFEDF0F5))
                }
            }
        }

        // Error message
        state.errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // Google map
        GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            cameraPositionState = cameraPositionState
        ) {
            // Selected marker
            state.selectedPlace?.let { place ->
                Marker(
                    state = MarkerState(
                        position = LatLng(place.latitude, place.longitude)
                    ),
                    title = place.name,
                    snippet = place.address
                )
            }
        }

        // Destination details
        state.selectedPlace?.let { place ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        place.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ExploreNavy
                    )

                    // Place address
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = ExploreOrange,
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(Modifier.width(5.dp))

                        Text(
                            place.address,
                            fontSize = 12.sp,
                            color = ExploreGray
                        )
                    }

                    // Save destination
                    Button(
                        onClick = { exploreViewModel.saveSelectedPlace() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExploreNavy
                        ),
                        contentPadding = PaddingValues(vertical = 9.dp)
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("Save Destination", fontSize = 14.sp)
                    }
                }
            }
        }

        // Success message
        state.message?.let { message ->
            Text(
                text = message,
                color = Color(0xFF16803C),
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Clear message
            LaunchedEffect(message) {
                kotlinx.coroutines.delay(2500)
                exploreViewModel.clearMessage()
            }
        }
    }
}

// Screen preview
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ExploreScreenPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ExploreBg)
        ) {
            // Preview header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ExploreNavy
                )

                Spacer(Modifier.width(16.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        "Explore Destinations",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ExploreNavy
                    )
                    Text(
                        "Discover places for your next trip",
                        fontSize = 12.sp,
                        color = ExploreGray
                    )
                }

                Icon(
                    Icons.Default.Favorite,
                    contentDescription = "Saved destinations",
                    tint = ExploreOrange
                )
            }

            // Preview search
            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search destinations...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Map placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .background(
                        Color(0xFFE3EAF3),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = ExploreOrange,
                        modifier = Modifier.size(42.dp)
                    )
                    Text(
                        "Google Maps Preview",
                        fontWeight = FontWeight.SemiBold,
                        color = ExploreNavy
                    )
                    Text("India", fontSize = 12.sp, color = ExploreGray)
                }
            }

            // Preview destination
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Eiffel Tower",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ExploreNavy
                    )
                    Text(
                        "7th arrondissement of Paris, France",
                        fontSize = 12.sp,
                        color = ExploreGray
                    )

                    // Preview save button
                    Button(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExploreNavy
                        )
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null)
                        Spacer(Modifier.width(7.dp))
                        Text("Save Destination")
                    }
                }
            }
        }
    }
}