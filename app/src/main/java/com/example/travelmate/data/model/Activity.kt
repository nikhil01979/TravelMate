package com.example.travelmate.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

// Activity table
@Entity(
    tableName = "activities",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["tripId"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tripId")]
)
data class Activity(
    // Auto activity ID
    @PrimaryKey(autoGenerate = true)
    val activityId: Int = 0,
    val tripId: Int,
    val userId: String,
    val activityName: String,
    val location: String,
    val activityDate: String,
    val startTime: String,
    val description: String = ""
)