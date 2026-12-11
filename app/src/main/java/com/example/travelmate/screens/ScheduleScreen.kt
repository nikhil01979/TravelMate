package com.example.travelmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelmate.data.model.Activity
import com.example.travelmate.data.model.Trip
import com.example.travelmate.notifications.NotificationScheduler
import com.example.travelmate.viewmodel.ScheduleViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Screen colors
private val ScheduleNavy = Color(0xFF173B68)
private val ScheduleOrange = Color(0xFFFF8A35)
private val ScheduleGray = Color(0xFF718096)
private val ScheduleBg = Color(0xFFF6F8FB)

// Main schedule screen
@Composable
fun ScheduleScreen(
    onBackClick: () -> Unit,
    scheduleViewModel: ScheduleViewModel = viewModel()
) {
    val state by scheduleViewModel.state.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Dialog visibility
    var showTripDialog by remember { mutableStateOf(false) }
    var showActivityDialog by remember { mutableStateOf(false) }
    var editingTrip by remember { mutableStateOf<Trip?>(null) }
    var editingActivity by remember { mutableStateOf<Activity?>(null) }

    // Handle success
    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            showTripDialog = false
            showActivityDialog = false
            editingTrip = null
            editingActivity = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScheduleBg)
            .padding(16.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ScheduleNavy
                )
            }

            Text(
                "My Travel Schedule",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ScheduleNavy
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "Manage your trips and planned activities",
            style = MaterialTheme.typography.bodyMedium,
            color = ScheduleGray
        )

        Spacer(Modifier.height(14.dp))

        // Create trip
        Button(
            onClick = {
                scheduleViewModel.clearMessages()
                editingTrip = null
                showTripDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ScheduleNavy
            )
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Create New Trip")
        }

        // Status messages
        state.errorMessage?.let { MessageCard(it, true) }
        state.successMessage?.let { MessageCard(it, false) }

        Spacer(Modifier.height(12.dp))

        // Trips and activities
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SectionHeading("My Trips", "${state.trips.size} trips")
            }

            // Empty trips
            if (state.trips.isEmpty()) {
                item {
                    EmptyMessage("No trips created yet. Create your first trip!")
                }
            }

            // Display trips
            items(
                items = state.trips,
                key = { "trip_${it.tripId}" }
            ) { trip ->
                TripCard(
                    trip = trip,
                    isSelected = state.selectedTrip?.tripId == trip.tripId,
                    onSelect = { scheduleViewModel.selectTrip(trip) },
                    onEdit = {
                        scheduleViewModel.clearMessages()
                        editingTrip = trip
                        showTripDialog = true
                    },
                    onDelete = {
                        // Cancel reminder
                        NotificationScheduler.cancelTripReminder(
                            context, trip.tripId
                        )
                        scheduleViewModel.deleteTrip(trip)
                    }
                )
            }

            // Selected trip
            state.selectedTrip?.let { trip ->
                item {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))

                    SectionHeading("Activities", trip.tripName)

                    // Add activity
                    Button(
                        onClick = {
                            scheduleViewModel.clearMessages()
                            editingActivity = null
                            showActivityDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScheduleOrange
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Activity")
                    }
                }

                // Empty activities
                if (state.activities.isEmpty()) {
                    item {
                        EmptyMessage("No activities added for this trip.")
                    }
                }

                // Display activities
                items(
                    items = state.activities,
                    key = { "activity_${it.activityId}" }
                ) { activity ->
                    ActivityCard(
                        activity = activity,
                        onEdit = {
                            scheduleViewModel.clearMessages()
                            editingActivity = activity
                            showActivityDialog = true
                        },
                        onDelete = {
                            // Cancel reminder
                            NotificationScheduler.cancelActivityReminder(
                                context, activity.activityId
                            )
                            scheduleViewModel.deleteActivity(activity)
                        }
                    )
                }
            }
        }
    }

    // Trip dialog
    if (showTripDialog) {
        TripDialog(
            existingTrip = editingTrip,
            errorMessage = state.errorMessage,
            onDismiss = {
                showTripDialog = false
                editingTrip = null
                scheduleViewModel.clearMessages()
            },
            onSave = { name, destination, start, end, description ->
                scheduleViewModel.saveTrip(
                    name, destination, start, end, description, editingTrip
                )
            }
        )
    }

    // Activity dialog
    if (showActivityDialog) {
        ActivityDialog(
            existingActivity = editingActivity,
            errorMessage = state.errorMessage,
            onDismiss = {
                showActivityDialog = false
                editingActivity = null
                scheduleViewModel.clearMessages()
            },
            onSave = { name, location, date, time, description ->
                scheduleViewModel.saveActivity(
                    name, location, date, time, description, editingActivity
                )
            }
        )
    }
}

// Section heading
@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Text(
            title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = ScheduleNavy
        )
        Text(subtitle, fontSize = 12.sp, color = ScheduleGray)
    }
}

// Status message
@Composable
private fun MessageCard(message: String, isError: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError)
                MaterialTheme.colorScheme.errorContainer
            else
                Color(0xFFE5F5E9)
        )
    ) {
        Text(
            message,
            modifier = Modifier.padding(12.dp),
            fontSize = 13.sp,
            color = if (isError)
                MaterialTheme.colorScheme.onErrorContainer
            else
                Color(0xFF16803C)
        )
    }
}

// Empty state
@Composable
private fun EmptyMessage(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Text(
            message,
            modifier = Modifier.padding(16.dp),
            fontSize = 13.sp,
            color = ScheduleGray
        )
    }
}

// Trip details card
@Composable
private fun TripCard(
    trip: Trip,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onSelect,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Trip heading
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    trip.tripName,
                    modifier = Modifier.weight(1f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScheduleNavy
                )

                // Selected status
                if (isSelected) {
                    Text(
                        "Selected",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ScheduleOrange
                    )
                }
            }

            Text(
                "Destination: ${trip.destination}",
                fontSize = 13.sp,
                color = ScheduleGray
            )

            // Trip dates
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = ScheduleGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "${trip.startDate} - ${trip.endDate}",
                    fontSize = 11.sp,
                    color = ScheduleGray
                )
            }

            // Trip description
            if (trip.description.isNotBlank()) {
                Text(
                    trip.description,
                    fontSize = 12.sp,
                    color = ScheduleGray
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 3.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Trip actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                ActionButton("Edit", Icons.Default.Edit, ScheduleNavy, onEdit)
                ActionButton(
                    "Delete", Icons.Default.Delete,
                    Color(0xFFD9534F), onDelete
                )
            }
        }
    }
}

// Activity details card
@Composable
private fun ActivityCard(
    activity: Activity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                activity.activityName,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ScheduleNavy
            )

            Text(
                "Location: ${activity.location}",
                fontSize = 13.sp,
                color = ScheduleGray
            )

            // Activity schedule
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = ScheduleGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    activity.activityDate,
                    fontSize = 11.sp,
                    color = ScheduleGray
                )
                Spacer(Modifier.width(12.dp))
                Icon(
                    Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = ScheduleGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    activity.startTime,
                    fontSize = 11.sp,
                    color = ScheduleGray
                )
            }

            // Activity description
            if (activity.description.isNotBlank()) {
                Text(
                    activity.description,
                    fontSize = 12.sp,
                    color = ScheduleGray
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 3.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // Activity actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                ActionButton("Edit", Icons.Default.Edit, ScheduleNavy, onEdit)
                ActionButton(
                    "Delete", Icons.Default.Delete,
                    Color(0xFFD9534F), onDelete
                )
            }
        }
    }
}

// Common action button
@Composable
private fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 0.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
            tint = color
        )
        Spacer(Modifier.width(3.dp))
        Text(text, fontSize = 12.sp, color = color)
    }
}

// Common dialog field
@Composable
private fun DialogField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    readOnly: Boolean = false,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        readOnly = readOnly,
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        shape = RoundedCornerShape(10.dp)
    )
}

// Common date field
@Composable
private fun DateField(
    value: String,
    label: String,
    onClick: () -> Unit
) {
    DialogField(
        value = value,
        onValueChange = {},
        label = label,
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = onClick) {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = "Select date",
                    tint = ScheduleNavy
                )
            }
        }
    )
}

// Dialog heading
@Composable
private fun DialogTitle(title: String) {
    Column {
        Text(
            title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = ScheduleNavy
        )
        Text(
            "Enter your details below",
            fontSize = 12.sp,
            color = ScheduleGray
        )
    }
}

// Trip form dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TripDialog(
    existingTrip: Trip?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    // Trip form values
    var name by remember(existingTrip) {
        mutableStateOf(existingTrip?.tripName ?: "")
    }
    var destination by remember(existingTrip) {
        mutableStateOf(existingTrip?.destination ?: "")
    }
    var startDate by remember(existingTrip) {
        mutableStateOf(existingTrip?.startDate ?: "")
    }
    var endDate by remember(existingTrip) {
        mutableStateOf(existingTrip?.endDate ?: "")
    }
    var description by remember(existingTrip) {
        mutableStateOf(existingTrip?.description ?: "")
    }

    // Picker visibility
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    // Date picker states
    val startPickerState = rememberDatePickerState(
        initialSelectedDateMillis = startDate.toDateMillisOrNull()
    )
    val endPickerState = rememberDatePickerState(
        initialSelectedDateMillis = endDate.toDateMillisOrNull()
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White,
        title = {
            DialogTitle(
                if (existingTrip == null) "Create Trip" else "Edit Trip"
            )
        },
        text = {
            // Trip input fields
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                DialogField(name, { name = it }, "Trip Name")
                DialogField(destination, { destination = it }, "Destination")

                // Start date
                DateField(
                    startDate,
                    "Start Date",
                    { showStartPicker = true }
                )

                // End date
                DateField(
                    endDate,
                    "End Date",
                    { showEndPicker = true }
                )

                DialogField(
                    description,
                    { description = it },
                    "Description",
                    singleLine = false
                )

                // Validation error
                errorMessage?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, destination, startDate, endDate, description)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScheduleNavy
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ScheduleGray)
            }
        }
    )

    // Start date picker
    if (showStartPicker) {
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        startPickerState.selectedDateMillis?.let {
                            startDate = formatPickerDate(it)
                        }
                        showStartPicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = startPickerState)
        }
    }

    // End date picker
    if (showEndPicker) {
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        endPickerState.selectedDateMillis?.let {
                            endDate = formatPickerDate(it)
                        }
                        showEndPicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = endPickerState)
        }
    }
}

// Activity form dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActivityDialog(
    existingActivity: Activity?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    // Activity form values
    var name by remember(existingActivity) {
        mutableStateOf(existingActivity?.activityName ?: "")
    }
    var location by remember(existingActivity) {
        mutableStateOf(existingActivity?.location ?: "")
    }
    var date by remember(existingActivity) {
        mutableStateOf(existingActivity?.activityDate ?: "")
    }
    var time by remember(existingActivity) {
        mutableStateOf(existingActivity?.startTime ?: "")
    }
    var description by remember(existingActivity) {
        mutableStateOf(existingActivity?.description ?: "")
    }

    // Picker visibility
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    // Date picker state
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = date.toDateMillisOrNull()
    )

    // Time picker state
    val initialTime = time.split(":")
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9,
        initialMinute = initialTime.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White,
        title = {
            DialogTitle(
                if (existingActivity == null) "Add Activity" else "Edit Activity"
            )
        },
        text = {
            // Activity input fields
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                DialogField(name, { name = it }, "Activity Name")
                DialogField(location, { location = it }, "Location")

                // Activity date
                DateField(
                    date,
                    "Activity Date",
                    { showDatePicker = true }
                )

                // Activity time
                DialogField(
                    value = time,
                    onValueChange = {},
                    label = "Start Time",
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { showTimePicker = true }) {
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = "Select time",
                                tint = ScheduleNavy
                            )
                        }
                    }
                )

                DialogField(
                    description,
                    { description = it },
                    "Description",
                    singleLine = false
                )

                // Validation error
                errorMessage?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, location, date, time, description)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScheduleNavy
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ScheduleGray)
            }
        }
    )

    // Activity date picker
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            date = formatPickerDate(it)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Activity time picker
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    "Select Activity Time",
                    fontWeight = FontWeight.Bold,
                    color = ScheduleNavy
                )
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        time = String.format(
                            Locale.US,
                            "%02d:%02d",
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Date format helpers
private fun formatPickerDate(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}

// Convert date value
private fun String.toDateMillisOrNull(): Long? {
    if (isBlank()) return null

    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        formatter.parse(this)?.time
    } catch (e: Exception) {
        null
    }
}

// Screen preview
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ScheduleScreenPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScheduleBg)
                .padding(16.dp)
        ) {
            // Preview header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ScheduleNavy
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "My Travel Schedule",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScheduleNavy
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "Manage your trips and planned activities",
                color = ScheduleGray,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(14.dp))

            // Preview create button
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScheduleNavy
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Create New Trip")
            }

            Spacer(Modifier.height(12.dp))

            // Sample trip
            SectionHeading("My Trips", "1 trip")

            TripCard(
                trip = Trip(
                    tripId = 1,
                    userId = "preview",
                    tripName = "London Vacation",
                    destination = "London",
                    startDate = "2026-12-20",
                    endDate = "2026-12-25",
                    description = "Explore the city and enjoy your holiday."
                ),
                isSelected = true,
                onSelect = {},
                onEdit = {},
                onDelete = {}
            )

            Spacer(Modifier.height(16.dp))

            // Sample activities
            SectionHeading("Activities", "London Vacation")

            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScheduleOrange
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Activity")
            }

            Spacer(Modifier.height(10.dp))

            // Preview activity
            ActivityCard(
                activity = Activity(
                    activityId = 1,
                    tripId = 1,
                    userId = "preview",
                    activityName = "Visit Tower Bridge",
                    location = "London",
                    activityDate = "2026-12-21",
                    startTime = "09:30",
                    description = "Explore the famous bridge."
                ),
                onEdit = {},
                onDelete = {}
            )
        }
    }
}