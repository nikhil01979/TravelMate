package com.example.travelmate.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.travelmate.data.dao.ExpenseDao
import com.example.travelmate.data.dao.TripDao
import com.example.travelmate.data.model.Activity
import com.example.travelmate.data.model.Expense
import com.example.travelmate.data.model.Trip
import com.example.travelmate.data.model.TripBudget

// Database setup
@Database(
    entities = [Trip::class, Activity::class, Expense::class,
        TripBudget::class],
    version = 1,
    exportSchema = false
)
abstract class TravelMateDatabase : RoomDatabase() {

    // Access Trip DAO
    abstract fun tripDao(): TripDao

    // Access Expenses DAO
    abstract fun expenseDao(): ExpenseDao

    companion object {

        // Database instance
        @Volatile
        private var INSTANCE: TravelMateDatabase? = null

        // Get database
        fun getDatabase(context: Context): TravelMateDatabase {

            return INSTANCE ?: synchronized(this) {

                // Create database
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TravelMateDatabase::class.java,
                    "travelmate_database" // database name
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}