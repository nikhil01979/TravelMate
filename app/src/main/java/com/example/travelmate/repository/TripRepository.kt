package com.example.travelmate.repository

import com.example.travelmate.data.dao.TripDao
import com.example.travelmate.data.model.Activity
import com.example.travelmate.data.model.Trip
import kotlinx.coroutines.flow.Flow

// Trip data repository
class TripRepository(
    private val tripDao: TripDao
) {

    // Get user trips
    fun getTrips(userId: String): Flow<List<Trip>> {
        return tripDao.getTrips(userId)
    }

    // Add trip and Returns generated ID
    suspend fun insertTrip(trip: Trip): Long {
        return tripDao.insertTrip(trip)
    }

    // Update trip
    suspend fun updateTrip(trip: Trip) {
        tripDao.updateTrip(trip)
    }

    // Delete trip
    suspend fun deleteTrip(
        tripId: Int,
        userId: String
    ) {
        tripDao.deleteTrip(tripId, userId)
    }

    // Get activities
    fun getActivities(
        tripId: Int,
        userId: String
    ): Flow<List<Activity>> {
        return tripDao.getActivities(tripId, userId)
    }

    // Add activity - Returns generated ID
    suspend fun insertActivity(activity: Activity): Long {
        return tripDao.insertActivity(activity)
    }

    // Update activity
    suspend fun updateActivity(activity: Activity) {
        tripDao.updateActivity(activity)
    }

    // Delete activity
    suspend fun deleteActivity(
        activityId: Int,
        userId: String
    ) {
        tripDao.deleteActivity(activityId, userId)
    }
}