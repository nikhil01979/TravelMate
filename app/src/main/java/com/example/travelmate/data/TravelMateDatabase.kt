package com.example.travelmate.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Database setup
@Database(
    entities = [Trip::class, Activity::class],
    version = 1,
    exportSchema = false
)
abstract class TravelMateDatabase : RoomDatabase() {

    // Access DAO
    abstract fun tripDao(): TripDao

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
                    "travelmate_database"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }
}