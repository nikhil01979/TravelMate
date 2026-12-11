package com.example.travelmate.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Expense table
@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["tripId"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["tripId"]), // Trip lookup
        Index(value = ["userId"]) // User lookup
    ]
)
// Expense Class
data class Expense(
    @PrimaryKey
    val expenseId: String,
    val tripId: Int,
    val userId: String,
    val amount: Double,
    val description: String,
    val category: String,
    val expenseDate: String,
    val createdAt: Long = System.currentTimeMillis()
)