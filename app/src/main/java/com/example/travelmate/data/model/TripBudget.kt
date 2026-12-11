package com.example.travelmate.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

// Budget table
@Entity(
    tableName = "trip_budgets",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["tripId"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)

// Trip Budget Class
data class TripBudget(
    @PrimaryKey
    val tripId: Int,
    val userId: String,
    val budgetAmount: Double,
    val updatedAt: Long = System.currentTimeMillis()
)