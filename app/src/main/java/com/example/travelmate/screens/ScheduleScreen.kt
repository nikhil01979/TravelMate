package com.example.travelmate.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelmate.data.model.Trip
import com.example.travelmate.data.model.Activity
import com.example.travelmate.viewmodel.ScheduleViewModel
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape

// Schedule screen
@Composable
fun ScheduleScreen(
    onBackClick: () -> Unit,
    scheduleViewModel: ScheduleViewModel = viewModel()
) {
    // Observe screen state
    val state by scheduleViewModel.state.collectAsStateWithLifecycle()

    // Dialog visibility
    var showTripDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }

    // Editing selections
    var editingTrip by remember { mutableStateOf<Trip?>(null) }
    var editingActivity by remember { mutableStateOf<Activity?>(null) }

    // Reload user trips
    LaunchedEffect(Unit) {
        scheduleViewModel.loadTrips()
    }

    // Handle successful saves
    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            if (showTripDialog) {
                showTripDialog = false
                editingTrip = null
            }

            if (showActivityDialog) {
                showActivityDialog = false
                editingActivity = null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Screen header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBackClick) {
                Text("Back")
            }

            Text(
                text = "TravelMate",
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            text = "My Travel Schedule",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Create trip
        Button(
            onClick = {
                scheduleViewModel.clearMessages()
                editingTrip = null
                showTripDialog = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create New Trip")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Display errors
        state.errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Display success
        state.successMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Scrollable content
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            // Trips heading
            item(key = "trips_header") {
                Text(
                    text = "My Trips (${state.trips.size})",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Empty trips
            if (state.trips.isEmpty()) {
                item(key = "empty_trips") {
                    Text(
                        text = "No trips created yet. Create your first trip!",
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Display trips
            items(
                items = state.trips,
                key = { trip -> "trip_${trip.tripId}" }
            ) { trip ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    onClick = {
                        scheduleViewModel.selectTrip(trip)
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = trip.tripName,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text("Destination: ${trip.destination}")

                        Text(
                            text = "${trip.startDate} to ${trip.endDate}"
                        )

                        // Optional description
                        if (trip.description.isNotBlank()) {
                            Text(
                                text = trip.description,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // Trip actions
                        Row(
                            horizontalArrangement = Arrangement.Start
                        ) {

                            TextButton(
                                onClick = {
                                    scheduleViewModel.clearMessages()
                                    editingTrip = trip
                                    showTripDialog = true
                                }
                            ) {
                                Text("Edit")
                            }

                            TextButton(
                                onClick = {
                                    scheduleViewModel.deleteTrip(trip)
                                }
                            ) {
                                Text("Delete")
                            }
                        }

                        // Selected trip
                        if (state.selectedTrip?.tripId == trip.tripId) {
                            Text(
                                text = "Selected Trip",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Selected trip activities
            state.selectedTrip?.let { trip ->

                item(key = "activities_header") {
                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Activities - ${trip.tripName}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Add activity
                    Button(
                        onClick = {
                            scheduleViewModel.clearMessages()
                            editingActivity = null
                            showActivityDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Activity")
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Empty activities
                if (state.activities.isEmpty()) {
                    item(key = "empty_activities") {
                        Text(
                            text = "No activities added for this trip.",
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Display activities
                items(
                    items = state.activities,
                    key = { activity -> "activity_${activity.activityId}" }
                ) { activity ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {

                            Text(
                                text = activity.activityName,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text("Location: ${activity.location}")
                            Text("Date: ${activity.activityDate}")
                            Text("Time: ${activity.startTime}")

                            // Optional description
                            if (activity.description.isNotBlank()) {
                                Text(activity.description)
                            }

                            // Activity actions
                            Row {
                                TextButton(
                                    onClick = {
                                        scheduleViewModel.clearMessages()
                                        editingActivity = activity
                                        showActivityDialog = true
                                    }
                                ) {
                                    Text("Edit")
                                }

                                TextButton(
                                    onClick = {
                                        scheduleViewModel.deleteActivity(activity)
                                    }
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Trip dialog
    if (showTripDialog) {
        TripDialog(
            existingTrip = editingTrip,
            onDismiss = {
                showTripDialog = false
                editingTrip = null
            },
            onSave = { name, destination, start, end, description ->

                scheduleViewModel.saveTrip(
                    name,
                    destination,
                    start,
                    end,
                    description,
                    editingTrip
                )
            }
        )
    }

    // Activity dialog
    if (showActivityDialog) {
        ActivityDialog(
            existingActivity = editingActivity,
            onDismiss = {
                showActivityDialog = false
                editingActivity = null
            },
            onSave = { name, location, date, time, description ->

                scheduleViewModel.saveActivity(
                    name,
                    location,
                    date,
                    time,
                    description,
                    editingActivity
                )
            }
        )
    }
}

// Trip form dialog
@Composable
private fun TripDialog(
    existingTrip: Trip?,
    onDismiss: () -> Unit,
    onSave: (
        String, String, String, String, String
    ) -> Unit
) {
    // Initialize trip name
    var name by remember(existingTrip) {
        mutableStateOf(existingTrip?.tripName ?: "")
    }

    // Initialize destination
    var destination by remember(existingTrip) {
        mutableStateOf(existingTrip?.destination ?: "")
    }

    // Initialize start date
    var startDate by remember(existingTrip) {
        mutableStateOf(existingTrip?.startDate ?: "")
    }

    // Initialize end date
    var endDate by remember(existingTrip) {
        mutableStateOf(existingTrip?.endDate ?: "")
    }

    // Initialize description
    var description by remember(existingTrip) {
        mutableStateOf(existingTrip?.description ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        // Dialog title
        title = {
            Text(
                if (existingTrip == null) {
                    "Create Trip"
                } else {
                    "Edit Trip"
                }
            )
        },

        // Trip input fields
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Trip Name") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Destination") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Start Date (YYYY-MM-DD)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("End Date (YYYY-MM-DD)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )
            }
        },

        // Save trip
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        destination,
                        startDate,
                        endDate,
                        description
                    )
                }
            ) {
                Text("Save")
            }
        },

        // Cancel editing
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Activity form dialog
@Composable
private fun ActivityDialog(
    existingActivity: Activity?,
    onDismiss: () -> Unit,
    onSave: (
        String, String, String, String, String
    ) -> Unit
) {
    // Initialize activity name
    var name by remember(existingActivity) {
        mutableStateOf(existingActivity?.activityName ?: "")
    }

    // Initialize location
    var location by remember(existingActivity) {
        mutableStateOf(existingActivity?.location ?: "")
    }

    // Initialize activity date
    var date by remember(existingActivity) {
        mutableStateOf(existingActivity?.activityDate ?: "")
    }

    // Initialize start time
    var time by remember(existingActivity) {
        mutableStateOf(existingActivity?.startTime ?: "")
    }

    // Initialize description
    var description by remember(existingActivity) {
        mutableStateOf(existingActivity?.description ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        // Dialog title
        title = {
            Text(
                if (existingActivity == null) {
                    "Add Activity"
                } else {
                    "Edit Activity"
                }
            )
        },

        // Activity input fields
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Activity Name") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Start Time (e.g. 09:30)") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") }
                )
            }
        },

        // Save activity
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        location,
                        date,
                        time,
                        description
                    )
                }
            ) {
                Text("Save")
            }
        },

        // Cancel editing
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


// Schedule Screen Preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "TravelMate Schedule Preview"
)
@Composable
fun ScheduleScreenPreview() {

    MaterialTheme {

        // Preview-only Schedule UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // Preview screen header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(onClick = {}) {
                    Text("Back")
                }

                Text(
                    text = "TravelMate",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Text(
                text = "My Travel Schedule",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Preview create trip button
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create New Trip")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preview trips heading
            Text(
                text = "My Trips (2)",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sample trip cards
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                item {

                    SchedulePreviewTripCard(
                        tripName = "London",
                        destination = "Tower Bridge Quay",
                        startDate = "2026-12-10",
                        endDate = "2026-12-15",
                        description = "Enjoy scenic riverside views at Tower Bridge Quay."
                    )
                }

                item {

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(12.dp))

                    // Preview activities heading
                    Text(
                        text = "Activities - London Vacation",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Preview add activity button
                    Button(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Activity")
                    }
                }

                item {

                    SchedulePreviewActivityCard(
                        activityName = "Tower Bridge Quay",
                        location = "River Thames, London, UK",
                        date = "2026-12-11",
                        time = "09:30",
                        description = "Enjoy scenic riverside views at Tower Bridge Quay."
                    )
                }
            }
        }
    }
}


// Preview-only Trip Card
@Composable
private fun SchedulePreviewTripCard(
    tripName: String,
    destination: String,
    startDate: String,
    endDate: String,
    description: String
) {

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = tripName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text("Destination: $destination")

            Text("$startDate to $endDate")

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall
            )

            // Preview trip actions
            Row {

                TextButton(onClick = {}) {
                    Text("Edit")
                }

                TextButton(onClick = {}) {
                    Text("Delete")
                }
            }

            Text(
                text = "Selected Trip",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}


// Preview-only Activity Card
@Composable
private fun SchedulePreviewActivityCard(
    activityName: String,
    location: String,
    date: String,
    time: String,
    description: String
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(12.dp)
    ) {

        Column(
            modifier = Modifier.padding(12.dp)
        ) {

            Text(
                text = activityName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text("Location: $location")

            Text("Date: $date")

            Text("Time: $time")

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall
            )

            // Preview activity actions
            Row {

                TextButton(onClick = {}) {
                    Text("Edit")
                }

                TextButton(onClick = {}) {
                    Text("Delete")
                }
            }
        }
    }
}