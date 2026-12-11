package com.example.travelmate.data.dao

import androidx.room.*
import com.example.travelmate.data.model.Trip
import com.example.travelmate.data.model.Activity
import kotlinx.coroutines.flow.Flow

// Trip DAO
@Dao
interface TripDao {

    // Get user trips
    @Query("SELECT * FROM trips WHERE userId = :userId ORDER BY startDate")
    fun getTrips(userId: String): Flow<List<Trip>>

    // Add trip - Returns generated ID
    @Insert
    suspend fun insertTrip(trip: Trip): Long

    // Edit trip
    @Update
    suspend fun updateTrip(trip: Trip)

    // Remove trip
    @Query("DELETE FROM trips WHERE tripId = :tripId AND userId = :userId")
    suspend fun deleteTrip(tripId: Int, userId: String)

    // Get trip activities
    @Query("""
        SELECT * FROM activities
        WHERE tripId = :tripId AND userId = :userId
        ORDER BY activityDate, startTime
    """)
    fun getActivities(
        tripId: Int,
        userId: String
    ): Flow<List<Activity>>

    // Add activity & Returns generated ID
    @Insert
    suspend fun insertActivity(activity: Activity): Long

    // Edit activity
    @Update
    suspend fun updateActivity(activity: Activity)

    // Remove activity
    @Query("""
        DELETE FROM activities
        WHERE activityId = :activityId AND userId = :userId
    """)
    suspend fun deleteActivity(
        activityId: Int,
        userId: String
    )
}
