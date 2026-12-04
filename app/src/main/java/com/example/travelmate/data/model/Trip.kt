package com.example.travelmate.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Trip table
@Entity(tableName = "trips")
data class Trip(
    // Auto trip ID
    @PrimaryKey(autoGenerate = true)
    val tripId: Int = 0,
    val userId: String,
    val tripName: String,
    val destination: String,
    val startDate: String,
    val endDate: String,
    val description: String = ""
)