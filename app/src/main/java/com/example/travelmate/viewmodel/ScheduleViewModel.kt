package com.example.travelmate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelmate.data.model.Activity
import com.example.travelmate.data.model.Trip
import com.example.travelmate.data.database.TravelMateDatabase
import com.example.travelmate.repository.TripRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

// Schedule screen state
data class ScheduleState(
    val trips: List<Trip> = emptyList(),
    val activities: List<Activity> = emptyList(),
    val selectedTrip: Trip? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

// Schedule view model
class ScheduleViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()

    // Initialize repository
    private val repository = TripRepository(
        TravelMateDatabase.getDatabase(application).tripDao()
    )

    // Manage screen state
    private val _state = MutableStateFlow(ScheduleState())
    val state: StateFlow<ScheduleState> = _state.asStateFlow()

    // Track active jobs
    private var tripsJob: Job? = null
    private var activitiesJob: Job? = null

    init {
        loadTrips()
    }

    // Get current user
    private fun currentUserId(): String? {
        return auth.currentUser?.uid
    }

    // Display error
    private fun showError(message: String) {
        _state.update {
            it.copy(
                errorMessage = message,
                successMessage = null
            )
        }
    }

    // Display success
    private fun showSuccess(message: String) {
        _state.update {
            it.copy(
                successMessage = message,
                errorMessage = null
            )
        }
    }

    // Validate date
    // Expected format: YYYY-MM-DD
    private fun parseDate(date: String): Long? {
        return try {
            val formatter = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            )
            formatter.isLenient = false

            val input = date.trim()
            val position = ParsePosition(0)
            val parsedDate = formatter.parse(input, position)

            if (
                parsedDate != null &&
                position.index == input.length
            ) {
                parsedDate.time
            } else {
                null
            }

        } catch (e: Exception) {
            null
        }
    }

    // Check date range
    private fun validDates(
        startDate: String,
        endDate: String
    ): Boolean {

        val start = parseDate(startDate)
        val end = parseDate(endDate)
        return start != null &&
                end != null &&
                end >= start
    }

    // Validate time
    private fun isValidTime(time: String): Boolean {
        return try {
            val formatter = SimpleDateFormat(
                "HH:mm",
                Locale.US
            )

            formatter.isLenient = false

            val input = time.trim()
            val position = ParsePosition(0)
            val parsedTime = formatter.parse(input, position)
            parsedTime != null &&
                    position.index == input.length
        } catch (e: Exception) {
            false
        }
    }

    // Load user trips
    fun loadTrips() {

        val userId = currentUserId()
        if (userId == null) {

            tripsJob?.cancel()
            activitiesJob?.cancel()

            _state.update {
                it.copy(
                    trips = emptyList(),
                    activities = emptyList(),
                    selectedTrip = null
                )
            }
            return
        }

        tripsJob?.cancel()
        tripsJob = viewModelScope.launch {

            try {

                repository.getTrips(userId).collect { trips ->
                    _state.update {
                        it.copy(trips = trips)
                    }
                    val selected = _state.value.selectedTrip
                    if (selected != null) {
                        val updatedTrip = trips.find {
                            it.tripId == selected.tripId
                        }
                        if (updatedTrip == null) {
                            selectTrip(null)
                        } else {
                            _state.update {
                                it.copy(selectedTrip = updatedTrip)
                            }
                        }
                    }
                }

            } catch (e: Exception) {
                showError("Unable to load trips.")
            }
        }
    }

    // Save trip details
    fun saveTrip(
        tripName: String,
        destination: String,
        startDate: String,
        endDate: String,
        description: String,
        existingTrip: Trip? = null
    ) {

        val userId = currentUserId()

        if (userId == null) {
            showError("Please log in to manage trips.")
            return
        }

        if (tripName.isBlank() || destination.isBlank()) {
            showError("Trip name and destination are required.")
            return
        }

        if (!validDates(startDate, endDate)) {
            showError(
                "Enter valid dates. End date must not be before start date. Use YYYY-MM-DD."
            )
            return
        }

        // Check trip ownership.
        if (existingTrip != null && existingTrip.userId != userId) {
            showError("You are not authorised to edit this trip.")
            return
        }

        viewModelScope.launch {

            try {

                val trip = Trip(
                    tripId = existingTrip?.tripId ?: 0,
                    userId = userId,
                    tripName = tripName.trim(),
                    destination = destination.trim(),
                    startDate = startDate.trim(),
                    endDate = endDate.trim(),
                    description = description.trim()
                )

                if (existingTrip == null) {

                    repository.insertTrip(trip)

                    showSuccess("Trip created successfully.")

                } else {

                    repository.updateTrip(trip)

                    showSuccess("Trip updated successfully.")
                }

            } catch (e: Exception) {

                showError(
                    "Unable to save trip: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }

    // Select trip
    fun selectTrip(trip: Trip?) {

        activitiesJob?.cancel()

        _state.update {
            it.copy(
                selectedTrip = trip,
                activities = emptyList()
            )
        }

        if (trip == null) return

        val userId = currentUserId()

        if (userId == null) {
            showError("Please log in to view activities.")
            return
        }

        if (trip.userId != userId) {

            showError("You are not authorised to view this trip.")

            selectTrip(null)

            return
        }

        activitiesJob = viewModelScope.launch {

            try {

                repository.getActivities(
                    trip.tripId,
                    userId
                ).collect { activities ->

                    // Check selected trip
                    if (
                        _state.value.selectedTrip?.tripId == trip.tripId
                    ) {

                        _state.update {
                            it.copy(activities = activities)
                        }
                    }
                }

            } catch (e: Exception) {
                showError("Unable to load activities.")
            }
        }
    }

    // Delete trip
    fun deleteTrip(trip: Trip) {

        val userId = currentUserId()

        if (userId == null) {
            showError("Please log in to delete trips.")
            return
        }

        if (trip.userId != userId) {
            showError("You are not authorised to delete this trip.")
            return
        }

        viewModelScope.launch {

            try {

                repository.deleteTrip(
                    trip.tripId,
                    userId
                )

                if (
                    _state.value.selectedTrip?.tripId == trip.tripId
                ) {
                    selectTrip(null)
                }

                showSuccess("Trip deleted successfully.")

            } catch (e: Exception) {
                showError("Unable to delete trip.")
            }
        }
    }

    // Save activity details
    fun saveActivity(
        activityName: String,
        location: String,
        activityDate: String,
        startTime: String,
        description: String,
        existingActivity: Activity? = null
    ) {

        val userId = currentUserId()
        val trip = _state.value.selectedTrip

        if (userId == null || trip == null) {
            showError("Please select a trip first.")
            return
        }

        if (trip.userId != userId) {
            showError("You are not authorised to manage this trip.")
            return
        }

        if (activityName.isBlank() || location.isBlank()) {
            showError("Activity name and location are required.")
            return
        }

        val parsedActivityDate = parseDate(activityDate)
        val parsedStartDate = parseDate(trip.startDate)
        val parsedEndDate = parseDate(trip.endDate)

        if (
            parsedActivityDate == null ||
            parsedStartDate == null ||
            parsedEndDate == null
        ) {
            showError("Enter valid dates using YYYY-MM-DD.")
            return
        }

        if (
            parsedActivityDate < parsedStartDate ||
            parsedActivityDate > parsedEndDate
        ) {
            showError("Activity date must be within the trip dates.")
            return
        }

        if (startTime.isBlank()) {
            showError("Please enter an activity start time.")
            return
        }

        // Validate time format
        if (!isValidTime(startTime)) {
            showError("Enter a valid start time using HH:mm.")
            return
        }

        // Check activity ownership
        if (existingActivity != null) {

            if (
                existingActivity.userId != userId ||
                existingActivity.tripId != trip.tripId
            ) {

                showError(
                    "You are not authorised to edit this activity."
                )

                return
            }
        }

        viewModelScope.launch {

            try {
                val activity = Activity(
                    activityId = existingActivity?.activityId ?: 0,
                    tripId = trip.tripId,
                    userId = userId,
                    activityName = activityName.trim(),
                    location = location.trim(),
                    activityDate = activityDate.trim(),
                    startTime = startTime.trim(),
                    description = description.trim()
                )
                if (existingActivity == null) {
                    repository.insertActivity(activity)
                    showSuccess("Activity added successfully.")
                } else {
                    repository.updateActivity(activity)
                    showSuccess("Activity updated successfully.")
                }
            } catch (e: Exception) {
                showError("Unable to save activity.")
            }
        }
    }

    // Delete activity
    fun deleteActivity(activity: Activity) {
        val userId = currentUserId()
        val selectedTrip = _state.value.selectedTrip

        if (userId == null || selectedTrip == null) {
            showError("Please select a trip first.")
            return
        }

        if (
            activity.userId != userId ||
            activity.tripId != selectedTrip.tripId
        ) {
            showError(
                "You are not authorised to delete this activity."
            )
            return
        }

        viewModelScope.launch {

            try {
                repository.deleteActivity(
                    activity.activityId,
                    userId
                )
                showSuccess("Activity deleted successfully.")

            } catch (e: Exception) {
                showError("Unable to delete activity.")
            }
        }
    }

    // Clear messages
    fun clearMessages() {

        _state.update {
            it.copy(
                errorMessage = null,
                successMessage = null
            )
        }
    }

    // Clear active jobs
    override fun onCleared() {
        super.onCleared()
        tripsJob?.cancel()
        activitiesJob?.cancel()
    }
}